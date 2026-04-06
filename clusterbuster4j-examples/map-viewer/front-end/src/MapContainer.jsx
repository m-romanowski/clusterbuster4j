import './MapContainer.css'
import L from 'leaflet'
import {startTransition, useEffect, useRef, useState} from "react";
import {MapContainer as LeafletMap, Marker, Popup, TileLayer} from 'react-leaflet'

const DEFAULT_CENTER = [51.5074, -0.1028]
const DEFAULT_ZOOM = 12

function escapeHtml(value) {
    return value
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;')
}

function createMarkerIcon(marker) {
    const label = marker.placeName
        ? `<span class="cluster-marker__label">${escapeHtml(marker.placeName)}</span>`
        : ''
    const singletonClass = marker.clusterSize === 1 ? ' cluster-marker--singleton' : ''

    return L.divIcon({
        className: 'cluster-marker-wrapper',
        html: `
            <div class="cluster-marker${singletonClass}">
                <span class="cluster-marker__count">${marker.clusterSize}</span>
                ${label}
            </div>
        `,
    })
}

function MarkerPopup({marker}) {
    return (
        <div className="marker-popup">
            <strong>{marker.clusterSize === 1 ? marker.placeName : 'Cluster marker'}</strong>
            <span>{marker.clusterSize} place{marker.clusterSize === 1 ? '' : 's'} in this marker</span>
        </div>
    )
}

function PlaceMarkers({markers}) {
    return markers.map((marker) => (
        <Marker
            key={`${marker.coords.lng}:${marker.coords.lat}:${marker.clusterSize}:${marker.placeName ?? 'cluster'}`}
            position={[marker.coords.lat, marker.coords.lng]}
            icon={createMarkerIcon(marker)}
        >
            <Popup>
                <MarkerPopup marker={marker}/>
            </Popup>
        </Marker>
    ))
}

function MapViewportStatus({map, isLoading, error, totalMarkers}) {
    const center = map?.getCenter()

    return (
        <div className="map-status">
            <div>
                <span className="map-status__label">Center</span>
                <strong>{center ? `${center.lat.toFixed(4)}, ${center.lng.toFixed(4)}` : 'Loading map...'}</strong>
            </div>
            <div>
                <span className="map-status__label">Zoom</span>
                <strong>{map?.getZoom() ?? '...'}</strong>
            </div>
            <div>
                <span className="map-status__label">Markers</span>
                <strong>{totalMarkers}</strong>
            </div>
            <div>
                <span className="map-status__label">Status</span>
                <strong>{error ?? (isLoading ? 'Loading markers...' : 'Ready')}</strong>
            </div>
        </div>
    )
}

function buildSearchParams(map) {
    const bounds = map.getBounds()

    return new URLSearchParams({
        zoom: String(map.getZoom()),
        north: String(bounds.getNorth()),
        east: String(bounds.getEast()),
        south: String(bounds.getSouth()),
        west: String(bounds.getWest()),
    })
}

function MappContainer() {
    const [map, setMap] = useState(null)
    const [markers, setMarkers] = useState([])
    const [isLoading, setIsLoading] = useState(false)
    const [error, setError] = useState(null)
    const abortRef = useRef(null)
    const viewportReloadScheduledRef = useRef(false)

    useEffect(() => {
        if (!map) {
            return
        }

        const loadMarkers = async () => {
            abortRef.current?.abort()
            const controller = new AbortController()
            abortRef.current = controller
            setIsLoading(true)
            setError(null)

            try {
                const response = await fetch(`/api/v1/places?${buildSearchParams(map)}`, {
                    signal: controller.signal,
                })
                if (!response.ok) {
                    throw new Error(`Request failed with status ${response.status}`)
                }

                const data = await response.json()
                startTransition(() => {
                    setMarkers(data)
                })
            } catch (cause) {
                if (cause.name !== 'AbortError') {
                    setError(cause.message)
                }
            } finally {
                if (!controller.signal.aborted) {
                    setIsLoading(false)
                }
            }
        }

        void loadMarkers()
        const handleViewportChange = () => {
            if (viewportReloadScheduledRef.current) {
                return
            }

            viewportReloadScheduledRef.current = true
            queueMicrotask(() => {
                viewportReloadScheduledRef.current = false
                void loadMarkers()
            })
        }

        map.on('moveend', handleViewportChange)
        map.on('zoomend', handleViewportChange)

        return () => {
            map.off('moveend', handleViewportChange)
            map.off('zoomend', handleViewportChange)
            viewportReloadScheduledRef.current = false
            abortRef.current?.abort()
        }
    }, [map])

    return (
        <section className="map-viewer">
            <MapViewportStatus map={map} isLoading={isLoading} error={error} totalMarkers={markers.length}/>
            <LeafletMap
                center={DEFAULT_CENTER}
                zoom={DEFAULT_ZOOM}
                scrollWheelZoom
                ref={setMap}
            >
                <TileLayer
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                />
                <PlaceMarkers markers={markers}/>
            </LeafletMap>
        </section>
    )
}

export default MappContainer
