import { useState } from 'react'

import './App.css'
import LibraryLogin from './components/LibraryLogin'
import Office from './components/Office'
import { Route, Routes } from 'react-router'
import LibraryMain from './components/LibraryMain'




function App() {
  // const [count, setCount] = useState(0)

  return (
    <>
      <Routes>
        <Route path="/" element={<LibraryLogin />}/>
        <Route path="/office" element={<Office />}/>
        <Route path="/main" element={<LibraryMain/>}/>
      </Routes>
      </>
    
  )
}

export default App
