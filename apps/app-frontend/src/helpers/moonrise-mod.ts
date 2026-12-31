// MoonRise Client: adds Fabric API and the bundled MoonRise mod to an instance
import { resolveResource } from '@tauri-apps/api/path'

import { get_project, get_project_versions } from '@/helpers/cache.js'
import {
	add_project_from_path,
	get_installed_project_ids,
	install_project_with_dependencies,
} from '@/helpers/instance'

export const MOD_GAME_VERSION = '1.21.11'

export async function addMoonRiseMod(instanceId: string): Promise<void> {
	const fabricApi = await get_project('fabric-api', 'must_revalidate')
	const installed = new Set(await get_installed_project_ids(instanceId))

	if (!installed.has(fabricApi.id)) {
		const versions = await get_project_versions(fabricApi.id, 'must_revalidate')
		const version = versions?.find(
			(item: { game_versions: string[]; loaders: string[] }) =>
				item.game_versions.includes(MOD_GAME_VERSION) && item.loaders.includes('fabric'),
		)
		if (!version) throw new Error('Fabric API was not found for this version.')
		await install_project_with_dependencies(instanceId, {
			project_id: fabricApi.id,
			version_id: version.id,
			content_type: 'mod',
		})
	}

	await add_project_from_path(instanceId, await resolveResource('moonrise-mod.jar'), 'mod')
}
