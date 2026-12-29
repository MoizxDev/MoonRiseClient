// MoonRise Client: adds well-known performance mods to a Fabric or Quilt instance
import { get_project, get_project_versions } from '@/helpers/cache.js'
import { get_installed_project_ids, install_project_with_dependencies } from '@/helpers/instance'

const MODS = ['sodium', 'lithium', 'ferrite-core', 'entityculling', 'immediatelyfast', 'dynamic-fps']

export async function boostInstance(instance: {
	id: string
	game_version: string
	loader: string
}): Promise<{ added: number; present: number; skipped: string[] }> {
	const installed = new Set(await get_installed_project_ids(instance.id))
	const result = { added: 0, present: 0, skipped: [] as string[] }

	for (const slug of MODS) {
		try {
			const project = await get_project(slug, 'must_revalidate')
			if (installed.has(project.id)) {
				result.present++
				continue
			}
			const versions = await get_project_versions(project.id, 'must_revalidate')
			const version = versions?.find(
				(item: { game_versions: string[]; loaders: string[] }) =>
					item.game_versions.includes(instance.game_version) &&
					item.loaders.includes(instance.loader),
			)
			if (!version) {
				result.skipped.push(slug)
				continue
			}
			await install_project_with_dependencies(instance.id, {
				project_id: project.id,
				version_id: version.id,
				content_type: 'mod',
			})
			result.added++
		} catch (error) {
			console.warn(`FPS Boost could not add ${slug}:`, error)
			result.skipped.push(slug)
		}
	}

	return result
}
