import {render, screen} from '@testing-library/react'
import {describe, expect, it, vi} from 'vitest'
import App from './App.jsx'

vi.mock('./MapContainer.jsx', () => ({
    default: function MapContainer() {
        return <div data-testid="map-container">Map container</div>
    },
}))

describe('App', () => {
    it('renders the example heading and map shell', () => {
        render(<App/>)

        expect(screen.getByRole('heading', {name: 'Map Viewer'})).toBeInTheDocument()
        expect(screen.getByText(/Move the map to load clustered markers/i)).toBeInTheDocument()
        expect(screen.getByTestId('map-container')).toBeInTheDocument()
    })
})
