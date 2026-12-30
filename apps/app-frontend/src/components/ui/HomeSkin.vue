<script setup lang="ts">
import { SkinPreviewRenderer } from '@modrinth/ui'
import { onMounted, ref } from 'vue'

import midnightSkin from '@/assets/moonrise/moonrise_skin_midnight.png?url'
import { get_default_user, users } from '@/helpers/auth'
import { get_available_skins, get_normalized_skin_texture } from '@/helpers/skins.ts'

// the player's own 3D skin; other account types see the MoonRise skin
const texture = ref<string>(midnightSkin)
const variant = ref<'SLIM' | 'CLASSIC' | 'UNKNOWN'>('CLASSIC')

onMounted(async () => {
	try {
		const current = await get_default_user()
		const account = (await users()).find(
			(item: { profile: { id: string } }) => item.profile.id === current,
		)
		if (String(account?.account_type).toLowerCase() !== 'microsoft') return

		const skin = (await get_available_skins()).find((item) => item.is_equipped)
		if (!skin) return
		texture.value = await get_normalized_skin_texture(skin)
		variant.value = skin.variant
	} catch (error) {
		console.warn('Could not load the home screen skin:', error)
	}
})
</script>

<template>
	<div class="moon-home-skin">
		<SkinPreviewRenderer :texture-src="texture" :variant="variant" :initial-rotation="0.3" />
	</div>
</template>

<style scoped>
.moon-home-skin {
	position: relative;
	width: 14rem;
	height: 18rem;
}
</style>
