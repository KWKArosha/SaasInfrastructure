import { API_BASE_URL } from './api.js'

export async function fetchAd(slot, signal) {
  const url = new URL('/api/ads', API_BASE_URL)
  url.searchParams.set('slot', slot)

  const response = await fetch(url, { signal })
  if (!response.ok) {
    throw new Error('Unable to load an ad for this slot.')
  }
  if (response.status === 204) {
    return null
  }
  return response.json()
}

export async function trackAdEvent(adId, eventType) {
  if (!['impressions', 'clicks'].includes(eventType)) {
    throw new Error('Unsupported ad event.')
  }

  const response = await fetch(`${API_BASE_URL}/api/ads/${encodeURIComponent(adId)}/${eventType}`, {
    method: 'POST',
    keepalive: true,
  })
  if (!response.ok) {
    throw new Error('Unable to record the ad event.')
  }
}
