import { useEffect, useRef, useState } from 'react'
import { fetchAd, trackAdEvent } from './adServer.js'

function AdSlot({ slot = 'main' }) {
  const [ad, setAd] = useState(null)
  const [error, setError] = useState('')
  const [hasNoAd, setHasNoAd] = useState(false)
  const [isLoading, setIsLoading] = useState(true)
  const trackedImpressions = useRef(new Set())

  useEffect(() => {
    const controller = new AbortController()
    let active = true

    const loadAd = async () => {
      setAd(null)
      setError('')
      setHasNoAd(false)
      setIsLoading(true)
      try {
        const creative = await fetchAd(slot, controller.signal)
        if (!active) {
          return
        }
        setAd(creative)
        setHasNoAd(!creative)

        if (creative && !trackedImpressions.current.has(creative.adId)) {
          trackedImpressions.current.add(creative.adId)
          trackAdEvent(creative.adId, 'impressions').catch(() => {
            if (active) {
              setError('The ad loaded, but its demo impression could not be recorded.')
            }
          })
        }
      } catch (loadError) {
        if (active && loadError.name !== 'AbortError') {
          setError(loadError.message)
        }
      } finally {
        if (active) {
          setIsLoading(false)
        }
      }
    }

    loadAd()
    return () => {
      active = false
      controller.abort()
    }
  }, [slot])

  const handleClick = () => {
    trackAdEvent(ad.adId, 'clicks').catch(() => {
      setError('The ad opened, but its demo click could not be recorded.')
    })
  }

  return (
    <aside className="ad-slot" aria-label="Advertisement">
      <div className="ad-slot-label">
        <span>ADVERTISEMENT</span>
        <span>{ad?.simulated === false ? 'SPONSORED' : 'SIMULATED'}</span>
      </div>
      {ad ? (
        <div className="ad-content">
          <div>
            <p className="ad-advertiser">{ad.advertiser}</p>
            <h2>{ad.headline}</h2>
            <p className="ad-description">{ad.description}</p>
          </div>
          <a
            className="ad-link"
            href={ad.clickUrl}
            target="_blank"
            rel="nofollow sponsored noopener noreferrer"
            onClick={handleClick}
          >
            {ad.callToAction}
            <span aria-hidden="true"> ↗</span>
          </a>
        </div>
      ) : (
        <p className={error ? 'ad-message error-text' : 'ad-message'}>
          {error || (isLoading ? 'Loading demo ad…' : hasNoAd ? 'No ad available for this slot.' : '')}
        </p>
      )}
      {error && ad && <p className="ad-message error-text">{error}</p>}
    </aside>
  )
}

export default AdSlot
