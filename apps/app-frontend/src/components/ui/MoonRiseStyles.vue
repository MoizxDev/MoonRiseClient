<script setup lang="ts">
import { openUrl } from '@tauri-apps/plugin-opener'

import auroraCape from '@/assets/moonrise/moonrise_cape_aurora.png?url'
import marsCape from '@/assets/moonrise/moonrise_cape_mars.png?url'
import midnightCape from '@/assets/moonrise/moonrise_cape_midnight.png?url'
import nebulaCape from '@/assets/moonrise/moonrise_cape_nebula.png?url'
import sunsetCape from '@/assets/moonrise/moonrise_cape_sunset.png?url'
import auroraSkin from '@/assets/moonrise/moonrise_skin_aurora.png?url'
import midnightSkin from '@/assets/moonrise/moonrise_skin_midnight.png?url'
import nebulaSkin from '@/assets/moonrise/moonrise_skin_nebula.png?url'

defineProps<{ canUse?: boolean }>()
const emit = defineEmits<{ use: [buffer: ArrayBuffer] }>()

const skins = [
	{ name: 'Midnight', url: midnightSkin },
	{ name: 'Nebula', url: nebulaSkin },
	{ name: 'Aurora', url: auroraSkin },
]
const capes = [
	{ name: 'Midnight', url: midnightCape },
	{ name: 'Nebula', url: nebulaCape },
	{ name: 'Mars', url: marsCape },
	{ name: 'Aurora', url: auroraCape },
	{ name: 'Sunset', url: sunsetCape },
]

async function use(url: string) {
	const response = await fetch(url)
	emit('use', await response.arrayBuffer())
}
</script>

<template>
	<section class="moon-styles">
		<h2>MoonRise skins</h2>
		<div class="moon-row">
			<div v-for="skin in skins" :key="skin.name" class="moon-item">
				<img :src="skin.url" :alt="`${skin.name} skin texture`" class="moon-skin" />
				<span>{{ skin.name }}</span>
				<button v-if="canUse" type="button" @click="use(skin.url)">Use</button>
				<a v-else :href="skin.url" :download="`moonrise_skin_${skin.name}.png`">Save file</a>
			</div>
		</div>
		<button type="button" @click="openUrl('https://ely.by/skins')">Change skin on Ely.by</button>
		<h2>MoonRise capes</h2>
		<p>These do not show in game yet. They arrive with the MoonRise mod.</p>
		<div class="moon-row">
			<div v-for="cape in capes" :key="cape.name" class="moon-item">
				<div
					class="moon-cape"
					role="img"
					:aria-label="`${cape.name} cape`"
					:style="{ backgroundImage: `url(${cape.url})` }"
				/>
				<span>{{ cape.name }}</span>
			</div>
		</div>
	</section>
</template>

<style scoped>
.moon-styles {
	margin: 1rem;
	padding: 1rem;
	border: 1px solid var(--surface-5);
	border-radius: var(--radius-lg);
	background: var(--surface-2);
}

.moon-row {
	display: flex;
	flex-wrap: wrap;
	gap: 1rem;
	margin-bottom: 1rem;
}

.moon-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 0.5rem;
}

.moon-skin {
	width: 6rem;
	height: 6rem;
	image-rendering: pixelated;
}

/* shows only the front face of the 64x32 cape texture */
.moon-cape {
	width: 60px;
	height: 96px;
	background-position: -6px -6px;
	background-size: 384px 192px;
	image-rendering: pixelated;
}
</style>
