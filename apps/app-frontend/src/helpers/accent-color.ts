// MoonRise Client: the player's own accent colour, saved on this PC
const KEY = 'moonrise-accent'
const PROPERTIES = ['--color-brand', '--color-brand-highlight', '--color-accent-contrast']

export function getAccent(): string {
	return localStorage.getItem(KEY) ?? ''
}

export function applyAccent(color: string = getAccent()): void {
	const style = document.documentElement.style
	if (!/^#[0-9a-f]{6}$/i.test(color)) {
		for (const property of PROPERTIES) style.removeProperty(property)
		return
	}
	const [red, green, blue] = [1, 3, 5].map((start) => parseInt(color.slice(start, start + 2), 16))
	const bright = red * 0.299 + green * 0.587 + blue * 0.114 > 140
	style.setProperty('--color-brand', color)
	style.setProperty('--color-brand-highlight', `${color}40`)
	style.setProperty('--color-accent-contrast', bright ? '#000000' : '#ffffff')
}

export function setAccent(color: string): void {
	if (color) localStorage.setItem(KEY, color)
	else localStorage.removeItem(KEY)
	applyAccent(color)
}
