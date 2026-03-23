import { Navigate, Route, Routes } from 'react-router-dom'
import CreateEventPage from './pages/CreateEventPage'
import EventDetailsPage from './pages/EventDetailsPage'
import EventListPage from './pages/EventListPage'

export default function App() {
  return (
    <div className="app-shell">
      <main className="page-shell">
        <Routes>
          <Route path="/" element={<EventListPage />} />
          <Route path="/events/:eventId" element={<EventDetailsPage />} />
          <Route path="/events/new" element={<CreateEventPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  )
}
