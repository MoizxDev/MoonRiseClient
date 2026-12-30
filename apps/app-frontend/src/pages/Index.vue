<script setup lang="ts">
import { PlayIcon, PlusIcon } from '@modrinth/assets'
import {
	ContextMenu,
	defineMessages,
	injectAuth,
	injectModrinthClient,
	injectNotificationManager,
	useVIntl,
} from '@modrinth/ui'
import { useQuery, useQueryClient } from '@tanstack/vue-query'
import dayjs from 'dayjs'
import { computed, inject, ref, watch } from 'vue'
import { onBeforeRouteLeave, RouterLink } from 'vue-router'

import LibrarySection from '@/components/ui/library/index.vue'
import { libraryScrollTop } from '@/components/ui/library/view-state'
import WelcomeScreen from '@/components/ui/WelcomeScreen.vue'
import RecentWorldsList from '@/components/ui/world/RecentWorldsList.vue'
import { useAppSettings } from '@/composables/use-app-settings.ts'
import AccountsCard from '@/features/minecraft-accounts/accounts-card.vue'
import { useHiddenInstances } from '@/features/library/hidden-instances/use-hidden-instances'
import { prefetchSharedInstanceLibrary } from '@/features/library/shared-instances/queries'
import HomeSkin from '@/components/ui/HomeSkin.vue'
import { boostInstance } from '@/helpers/fps-boost'
import { run } from '@/helpers/instance'
import { traceStartupStep } from '@/helpers/startup-debug'
import { instanceListQueryOptions } from '@/pages/instance/query-options'
import { skipCreateInstanceOnboarding } from '@/platform/app-lib/onboarding-checklist/commands'
import { injectOnboardingChecklist } from '@/providers/onboarding-checklist'
import { useRootBreadcrumb } from '@/shared/breadcrumbs'

defineOptions({
	name: 'LibraryPage',
})

const { formatMessage } = useVIntl()
const { handleError } = injectNotificationManager()
const { hasCreatedInstance, isReady } = injectOnboardingChecklist()
const showCreationModal = inject<() => void>('showCreationModal')
const pageOptions = ref<InstanceType<typeof ContextMenu>>()
const appSettings = useAppSettings()
const { hiddenIds: hiddenInstanceIds } = useHiddenInstances()
const auth = injectAuth()
const modrinthClient = injectModrinthClient()
const queryClient = useQueryClient()
onBeforeRouteLeave(() => {
	libraryScrollTop.value = document.querySelector('.app-viewport')?.scrollTop ?? 0
})

const messages = defineMessages({
	home: {
		id: 'app.navigation.home',
		defaultMessage: 'Home',
	},
	newInstance: {
		id: 'app.library.context-menu.create-instance',
		defaultMessage: 'New instance',
	},
	libraryActionsLabel: {
		id: 'app.library.actions.label',
		defaultMessage: 'Library actions',
	},
})

useRootBreadcrumb({
	slot: 'root',
	id: 'home',
	label: formatMessage(messages.home),
	to: '/',
	visual: { type: 'icon', component: PlayIcon },
})

watch(
	() => (isReady.value && !hasCreatedInstance.value ? auth.user.value?.id : null),
	(userId) => {
		if (!userId) return
		prefetchSharedInstanceLibrary(queryClient, modrinthClient, userId).catch((error) =>
			console.warn('Failed to prefetch shared instance library:', error),
		)
	},
	{ immediate: true },
)

function skipWelcomeScreen() {
	skipCreateInstanceOnboarding().catch(handleError)
}

const instancesQuery = useQuery(instanceListQueryOptions())
const instances = computed(() => instancesQuery.data.value ?? [])
if (hasCreatedInstance.value) {
	await traceStartupStep('Load library instances', () => instancesQuery.suspense()).catch(
		handleError,
	)
}

const recentInstances = computed(() =>
	instances.value
		.filter((instance) => !instance.launch_blocked && !hiddenInstanceIds.value.has(instance.id))
		.sort((a, b) => dayjs(b.last_played ?? b.created).diff(dayjs(a.last_played ?? a.created))),
)

const pickedId = ref<string>()
const homeInstances = computed(() => recentInstances.value.slice(0, 4))
const lastInstance = computed(
	() =>
		homeInstances.value.find((instance) => instance.id === pickedId.value) ??
		homeInstances.value[0],
)

const boosting = ref(false)
const boostMessage = ref('')

async function boost() {
	const instance = lastInstance.value
	if (!instance || boosting.value) return
	if (instance.loader !== 'fabric' && instance.loader !== 'quilt') {
		boostMessage.value = 'FPS Boost needs a Fabric or Quilt instance.'
		return
	}
	boosting.value = true
	boostMessage.value = `Adding mods to ${instance.name}…`
	try {
		const { added, present, skipped } = await boostInstance(instance)
		boostMessage.value = `Added ${added}, already there ${present}, skipped ${skipped.length}.`
	} catch (error) {
		boostMessage.value = ''
		handleError(error as Error)
	} finally {
		boosting.value = false
	}
}

function showLibrary() {
	document.querySelector('[data-moon-library]')?.scrollIntoView({ behavior: 'smooth' })
}
const launching = ref(false)

async function launchLast() {
	const instance = lastInstance.value
	if (!instance || launching.value) return
	launching.value = true
	try {
		await run(instance.id)
	} catch (error) {
		handleError(error as Error)
	} finally {
		launching.value = false
	}
}

function openPageContextMenu(event: MouseEvent) {
	if (
		!(event.target instanceof HTMLElement) ||
		!event.target.hasAttribute('data-library-page-background')
	) {
		return
	}

	event.preventDefault()
	event.stopPropagation()
	pageOptions.value?.open(event, [
		{
			id: 'new_instance',
			label: formatMessage(messages.newInstance),
			icon: PlusIcon,
			action: () => showCreationModal?.(),
		},
	])
}
</script>

<template>
	<WelcomeScreen v-if="isReady && !hasCreatedInstance" @skip="skipWelcomeScreen" />
	<div
		v-else-if="isReady"
		data-library-page-background
		class="flex flex-col gap-3 p-6"
		@contextmenu="openPageContextMenu"
	>
		<section class="moon-home">
			<svg class="moon-shape" viewBox="0 0 100 100" aria-hidden="true">
				<path d="M62 10 A40 40 0 1 0 89 68 A33 33 0 0 1 62 10 Z" />
			</svg>
			<div class="moon-orbit" aria-hidden="true">
				<i v-for="star in 5" :key="star" :style="{ '--turn': `${star * 72}deg` }">✦</i>
			</div>
			<div class="moon-twinkle" aria-hidden="true" />
			<div class="moon-center">
				<HomeSkin />
				<h1>MOONRISE</h1>
			</div>
			<div class="moon-column moon-left">
				<button
					v-for="instance in homeInstances"
					:key="instance.id"
					type="button"
					class="moon-glass"
					:class="{ picked: instance.id === lastInstance?.id }"
					@click="pickedId = instance.id"
				>
					{{ instance.name }}
				</button>
				<button type="button" class="moon-glass" @click="showCreationModal?.()">
					+ New instance
				</button>
			</div>
			<div class="moon-column moon-right">
				<Suspense>
					<AccountsCard />
				</Suspense>
				<button type="button" class="moon-glass" :disabled="boosting || !lastInstance" @click="boost">
					{{ boosting ? 'Boosting…' : 'FPS Boost' }}
				</button>
				<small v-if="boostMessage" role="status">{{ boostMessage }}</small>
				<RouterLink class="moon-glass" to="/browse/mod">Mods</RouterLink>
				<button type="button" class="moon-glass" @click="showLibrary">All instances</button>
			</div>
			<button v-if="lastInstance" class="moon-launch" :disabled="launching" @click="launchLast">
				<strong>{{ launching ? 'STARTING…' : 'LAUNCH' }}</strong>
				<span>{{ lastInstance.loader }} {{ lastInstance.game_version }}</span>
			</button>
		</section>
		<div class="moon-jump">
			<RecentWorldsList
			v-if="recentInstances?.length > 0 && appSettings.showJumpIn"
			:recent-instances="recentInstances"
		/>
		</div>
		<div data-moon-library class="moon-library">
			<LibrarySection :instances="instances" />
		</div>
		<ContextMenu ref="pageOptions" :label="formatMessage(messages.libraryActionsLabel)" />
	</div>
</template>

<style scoped>
.moon-home {
	position: relative;
	display: grid;
	grid-template-columns: minmax(10rem, 14rem) 1fr minmax(10rem, 15rem);
	grid-template-rows: 1fr auto;
	gap: 1rem;
	min-height: calc(100vh - var(--top-bar-height) - 3rem);
	padding: 1.5rem;
	overflow: hidden;
	border-radius: var(--radius-xl);
	color: var(--color-text-primary);
	background:
		radial-gradient(2px 2px at 12% 14%, var(--color-text-primary) 99%, transparent),
		radial-gradient(2px 2px at 34% 8%, var(--color-text-primary) 99%, transparent),
		radial-gradient(2px 2px at 66% 16%, var(--color-text-primary) 99%, transparent),
		radial-gradient(2px 2px at 90% 9%, var(--color-text-primary) 99%, transparent),
		radial-gradient(ellipse 60% 22% at 10% 104%, var(--surface-1) 99%, transparent),
		radial-gradient(ellipse 70% 24% at 90% 106%, var(--surface-1) 99%, transparent),
		linear-gradient(
			180deg,
			var(--surface-1) 0%,
			var(--surface-3) 55%,
			color-mix(in srgb, var(--color-brand) 35%, var(--surface-3)) 100%
		);
}

.moon-shape {
	position: absolute;
	top: 6%;
	left: 50%;
	width: 13rem !important;
	height: 13rem !important;
	transform: translateX(-50%);
	fill: var(--surface-1);
	filter: drop-shadow(0 0 30px var(--color-brand));
}

.moon-home h1 {
	grid-column: 2;
	grid-row: 1;
	align-self: center;
	justify-self: center;
	margin: 6rem 0 0;
	font-size: 2.75rem;
	letter-spacing: 0.4rem;
	color: var(--color-text-primary);
}

.moon-column {
	z-index: 1;
	display: flex;
	flex-direction: column;
	justify-content: center;
	gap: 0.75rem;
	min-width: 0;
}

.moon-left {
	grid-column: 1;
	grid-row: 1;
}

.moon-right {
	grid-column: 3;
	grid-row: 1;
}

.moon-glass {
	min-height: 3rem;
	padding: 0.75rem 1rem;
	overflow: hidden;
	border: 1px solid var(--surface-5);
	border-radius: var(--radius-lg);
	background: var(--surface-2);
	color: var(--color-text-primary);
	font-weight: 600;
	text-align: left;
	text-overflow: ellipsis;
	white-space: nowrap;
	cursor: pointer;
}

.moon-glass:hover,
.moon-glass.picked {
	border-color: var(--color-brand);
}

.moon-launch {
	z-index: 1;
	grid-column: 2;
	grid-row: 2;
	justify-self: center;
	display: flex;
	flex-direction: column;
	align-items: center;
	width: min(100%, 24rem);
	padding: 1rem;
	border: 0;
	border-radius: 999px;
	background: var(--color-brand);
	color: var(--color-accent-contrast);
	box-shadow: 0 0 40px var(--color-brand-highlight);
	cursor: pointer;
}

.moon-launch strong {
	font-size: 1.9rem;
}

.moon-launch:disabled {
	opacity: 0.6;
	cursor: wait;
}

.moon-orbit {
	position: absolute;
	top: calc(6% + 6.5rem);
	left: 50%;
	width: 0;
	height: 0;
	animation: moon-spin 40s linear infinite;
}

.moon-orbit i {
	position: absolute;
	color: var(--color-brand);
	font-style: normal;
	transform: rotate(var(--turn)) translateY(-8.5rem);
	animation: moon-blink 3s ease-in-out infinite;
}

.moon-orbit i:nth-child(even) {
	font-size: 0.7rem;
	animation-delay: 1.5s;
}

.moon-twinkle {
	position: absolute;
	inset: 0;
	pointer-events: none;
	background:
		radial-gradient(1.5px 1.5px at 22% 30%, var(--color-text-primary) 99%, transparent),
		radial-gradient(1.5px 1.5px at 78% 24%, var(--color-text-primary) 99%, transparent),
		radial-gradient(2px 2px at 70% 62%, var(--color-brand) 99%, transparent),
		radial-gradient(1.5px 1.5px at 29% 72%, var(--color-brand) 99%, transparent);
	animation: moon-blink 4s ease-in-out infinite;
}

@keyframes moon-spin {
	to {
		rotate: 360deg;
	}
}

@keyframes moon-blink {
	50% {
		opacity: 0.25;
	}
}

@media (prefers-reduced-motion: reduce) {
	.moon-orbit,
	.moon-orbit i,
	.moon-twinkle {
		animation: none;
	}
}

/* server and world cards side by side */
.moon-jump :deep(.grid-when-huge) {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(17rem, 1fr));
}

.moon-jump :deep(.clickable-card) {
	display: flex;
	flex-direction: column;
	height: 100%;
	text-align: center;
	border-color: var(--surface-4);
	border-radius: var(--radius-xl);
	background: var(--surface-2);
}

.moon-library {
	padding: 1.25rem;
	border: 1px solid var(--surface-4);
	border-radius: var(--radius-xl);
	background: var(--surface-2);
}

.moon-jump :deep(.clickable-card),
.moon-library :deep([data-library-instance-card]) {
	transition:
		translate 0.2s,
		border-color 0.2s;
}

.moon-jump :deep(.clickable-card:hover),
.moon-library :deep([data-library-instance-card]:hover) {
	translate: 0 -4px;
	border-color: var(--color-brand);
}

.moon-center {
	z-index: 1;
	grid-column: 2;
	grid-row: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: flex-end;
}

.moon-center h1 {
	margin: 0;
}

/* let the taller server cards show in full */
.moon-jump :deep(.jump-back-in-item) {
	height: auto;
}
</style>
