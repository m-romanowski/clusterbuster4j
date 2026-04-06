import './App.css'
import MapContainer from "./MapContainer.jsx";

function App() {
    return (
        <main className="app-shell">
            <header className="app-header">
                <p className="app-eyebrow">clusterbuster4j example</p>
                <h1>Map Viewer</h1>
                <p className="app-copy">
                    Move the map to load clustered markers. Cluster badges show the number of places aggregated at the
                    current zoom level. Singleton markers also reveal the place name.
                </p>
            </header>
            <MapContainer/>
        </main>
    )
}

export default App
