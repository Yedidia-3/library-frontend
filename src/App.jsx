import { Route, Routes } from 'react-router'
import LibraryLogin from './components/LibraryLogin'
import Office from './components/Office'
import LibraryMain from './components/LibraryMain'

function App() {
  return (
    <div className="min-h-screen bg-[#ffe14d] text-black">
      <Routes>
        <Route path="/" element={<LibraryLogin />} />
        <Route path="/office" element={<Office />} />
        <Route path="/main" element={<LibraryMain />} />
      </Routes>
    </div>
  )
}

export default App
