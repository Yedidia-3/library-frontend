import { useState } from "react";
import LibraryButton from "./LibraryButton";
import LibraryHeader from "./LibraryHeader";

function LibraryMain() {
  const [count, setCount] = useState(0);

  function incrementNumber() {
    setCount(count + 1);
    console.log("This is the increment value" + count);
  }

  return (
    <div className="px-4 py-8">
      <LibraryHeader />
      <main className="mx-auto mt-10 max-w-xl border-4 border-navy bg-white p-6 text-left shadow-[8px_8px_0_0_#1e3e6d]">
        <h2 className="mb-2 text-4xl font-black uppercase text-ink">Welcoming Page</h2>
        <p className="mb-6 font-bold text-laurel">Competence &amp; Dignity</p>
        <LibraryButton buttonLabel="Increment" buttonAction={incrementNumber} />
        <div className="mt-6 border-4 border-navy bg-sun px-4 py-3 font-black text-ink">
          Increment value is {count}
        </div>
      </main>
    </div>
  )
}

export default LibraryMain
