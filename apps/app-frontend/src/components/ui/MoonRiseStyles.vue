<script setup lang="ts">
import { openUrl } from '@tauri-apps/plugin-opener'
import { ref, watch } from 'vue'

import auroraCape from '@/assets/moonrise/moonrise_cape_aurora.png?url'
import marsCape from '@/assets/moonrise/moonrise_cape_mars.png?url'
import midnightCape from '@/assets/moonrise/moonrise_cape_midnight.png?url'
import nebulaCape from '@/assets/moonrise/moonrise_cape_nebula.png?url'
import sunsetCape from '@/assets/moonrise/moonrise_cape_sunset.png?url'
import auroraSkin from '@/assets/moonrise/moonrise_skin_aurora.png?url'
import midnightSkin from '@/assets/moonrise/moonrise_skin_midnight.png?url'
import nebulaSkin from '@/assets/moonrise/moonrise_skin_nebula.png?url'

const props = defineProps<{ canUse?: boolean; elyName?: string }>()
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

const preview = ref<HTMLCanvasElement>()
const previewState = ref('')
const reload = ref(0)

// front view of a skin texture: [source x, source y, width, height, target x, target y]
const PARTS = [
	[8, 8, 8, 8, 4, 0],
	[20, 20, 8, 12, 4, 8],
	[44, 20, 4, 12, 0, 8],
	[36, 52, 4, 12, 12, 8],
	[4, 20, 4, 12, 4, 20],
	[20, 52, 4, 12, 8, 20],
]

watch(
	[() => props.elyName, preview, reload],
	([name, canvas]) => {
		if (!name || !canvas) return
		previewState.value = 'Loading your Ely.by skin…'
		const image = new Image()
		image.onload = () => {
			const context = canvas.getContext('2d')
			if (!context) return
			context.clearRect(0, 0, 16, 32)
			const oldFormat = image.height < 64
			for (const [sx, sy, w, h, dx, dy] of PARTS) {
				// old 64x32 skins reuse the right arm and leg for the left side
				const x = oldFormat && sy === 52 ? (sx === 36 ? 44 : 4) : sx
				const y = oldFormat && sy === 52 ? 20 : sy
				context.drawImage(image, x, y, w, h, dx, dy, w, h)
			}
			previewState.value = ''
		}
		image.onerror = () => {
			previewState.value = 'No Ely.by skin found for this name.'
		}
		image.src = `https://skinsystem.ely.by/skins/${encodeURIComponent(name)}.png?t=${Date.now()}`
	},
	{ immediate: true },
)

async function use(url: string) {
	const response = await fetch(url)
	emit('use', await response.arrayBuffer())
}
</script>

<template>
	<section class="moon-styles">
		<div v-if="elyName" class="moon-item">
			<h2>Your Ely.by skin</h2>
			<canvas ref="preview" width="16" height="32" class="moon-preview" />
			<span role="status">{{ previewState }}</span>
			<button type="button" @click="reload++">Reload skin</button>
		</div>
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

.moon-preview {
	width: 8rem;
	height: 16rem;
	image-rendering: pixelated;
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
