import {act, render, screen, waitFor} from '@testing-library/react'
import {afterEach, beforeEach, describe, expect, it, vi} from 'vitest'
import MapContainer from './MapContainer.jsx'

const mapHandlers = new Map()
const leafletMapProps = []

const fakeMap = {
    getCenter: () => ({lat: 51.5074, lng: -0.1028}),
    getZoom: () => 12,
    getBounds: () => ({
        getNorth: () => 51.57,
        getEast: () => 0.03,
        getSouth: () => 51.46,
        getWest: () => -0.16,
    }),
    on: vi.fn((event, handler) => mapHandlers.set(event, handler)),
    off: vi.fn((event) => mapHandlers.delete(event)),
    panBy: vi.fn(),
    zoomIn: vi.fn(),
    zoomOut: vi.fn(),
}

vi.mock('leaflet', () => ({
    default: {
        divIcon: vi.fn(({html}) => ({html})),
    },
}))

vi.mock('react-leaflet', async () => {
    const React = await import('react')

    function LeafletMap(props) {
        const {children, ref} = props
        leafletMapProps.push(props)
        React.useEffect(() => {
            ref?.(fakeMap)
            return () => ref?.(null)
        }, [ref])

        return <div data-testid="leaflet-map">{children}</div>
    }

    function Marker({children, icon}) {
        return (
            <div data-testid="marker">
                <div dangerouslySetInnerHTML={{__html: icon.html}}/>
                {children}
            </div>
        )
    }

    function Popup({children}) {
        return <div>{children}</div>
    }

    function TileLayer() {
        return <div data-testid="tile-layer"/>
    }

    return {
        MapContainer: LeafletMap,
        Marker,
        Popup,
        TileLayer,
    }
})

describe('MapContainer', () => {
    const flushViewportReload = async () => {
        await act(async () => {
            await Promise.resolve()
            await Promise.resolve()
        })
    }

    beforeEach(() => {
        mapHandlers.clear()
        leafletMapProps.length = 0
        fakeMap.panBy.mockReset()
        fakeMap.zoomIn.mockReset()
        fakeMap.zoomOut.mockReset()
        vi.stubGlobal('fetch', vi.fn())
    })

    afterEach(() => {
        vi.restoreAllMocks()
        vi.unstubAllGlobals()
    })

    it('loads and renders cluster markers', async () => {
        fetch.mockResolvedValue({
            ok: true,
            json: async () => ([
                {
                    clusterSize: 3,
                    placeName: null,
                    coords: {lat: 51.5, lng: -0.1},
                },
                {
                    clusterSize: 1,
                    placeName: 'London Eye',
                    coords: {lat: 51.5033, lng: -0.1195},
                },
            ]),
        })

        render(<MapContainer/>)
        await flushViewportReload()

        await waitFor(() => {
            expect(fetch).toHaveBeenCalledTimes(1)
        })

        expect(await screen.findAllByText('London Eye')).toHaveLength(2)
        expect(screen.getByText('3')).toBeInTheDocument()
        expect(screen.getByText('1')).toBeInTheDocument()
        expect(screen.getByText('Markers')).toBeInTheDocument()
    })

    it('shows request errors in the status panel', async () => {
        fetch.mockResolvedValue({
            ok: false,
            status: 500,
        })

        render(<MapContainer/>)
        await flushViewportReload()

        expect(await screen.findByText('Request failed with status 500')).toBeInTheDocument()
    })

    it('coalesces zoom and move events into a single reload', async () => {
        fetch.mockResolvedValue({
            ok: true,
            json: async () => ([]),
        })

        render(<MapContainer/>)
        await flushViewportReload()

        await waitFor(() => {
            expect(fetch).toHaveBeenCalledTimes(1)
        })

        mapHandlers.get('zoomend')?.()
        mapHandlers.get('moveend')?.()

        await flushViewportReload()

        await waitFor(() => {
            expect(fetch).toHaveBeenCalledTimes(2)
        })
    })

    it('zooms with the mouse wheel around the map center', () => {
        fetch.mockResolvedValue({
            ok: true,
            json: async () => ([]),
        })

        render(<MapContainer/>)

        expect(leafletMapProps.at(-1)).toMatchObject({
            scrollWheelZoom: 'center',
        })
    })

    it('handles keyboard pan and zoom shortcuts', async () => {
        fetch.mockResolvedValue({
            ok: true,
            json: async () => ([]),
        })

        render(<MapContainer/>)
        await flushViewportReload()

        window.dispatchEvent(new KeyboardEvent('keydown', {key: 'p'}))
        window.dispatchEvent(new KeyboardEvent('keydown', {key: 'L'}))
        window.dispatchEvent(new KeyboardEvent('keydown', {key: 'j'}))
        window.dispatchEvent(new KeyboardEvent('keydown', {key: 'K'}))

        expect(fakeMap.panBy).toHaveBeenNthCalledWith(1, [0, -160])
        expect(fakeMap.panBy).toHaveBeenNthCalledWith(2, [0, 160])
        expect(fakeMap.zoomOut).toHaveBeenCalledTimes(1)
        expect(fakeMap.zoomIn).toHaveBeenCalledTimes(1)
    })
})
