import { Link } from 'react-router';

function LibraryHeader() {
    // const LibraryHeader = "LIBRARY MANAGEMENT SYSTEM";
    // const TitleOfList = "The list of available books";

    // let message;
    // const books = [
    //     {
    //         code: "SOD001",
    //         name: "Software Development",
    //         price: 100
    //     },
    //     {
    //         code: "SEN001",
    //         name: "Software Engineering",
    //         price: 90
    //     },
    //     {
    //         code: "FIN001",
    //         name: "Finance Mastery",
    //         price: 100
    //     },
    //     {
    //         code: "ACC001",
    //         name: "Financial Accounting",
    //         price: 100
    //     }

    // ]

  const linkClass =
    "border-4 border-navy bg-white px-4 py-2 font-black uppercase text-navy no-underline shadow-[4px_4px_0_0_#1e3e6d] active:translate-x-1 active:translate-y-1 active:shadow-none";

  return (
    <aside className="flex flex-wrap items-center justify-center gap-4">
      <img
        src="/jericho-logo.png"
        alt="Jericho School"
        className="h-16 w-16 border-4 border-navy bg-black object-contain shadow-[4px_4px_0_0_#1e3e6d]"
      />
      <Link to="/main" className={linkClass}>Dashboard</Link>
      <Link to="/" className={linkClass}>Login</Link>
      <Link to="/office" className={linkClass}>Office</Link>
    </aside>
  )
}

export default LibraryHeader
