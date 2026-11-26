import React from 'react'
import { Link, Route, Routes } from 'react-router';

function LibraryHeader({LibraryHeader, submenue}) {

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
  return (
    // <div>
    //     <h1>{LibraryHeader}</h1>
    //     <div>
    //         <h2>{TitleOfList}</h2>
    //         <ol>
    //             {books.map(book => <li key={book.code}> The book name is {book.name} and this is the price {book.price}</li>)}
    //         </ol>
    //         <div>The total price for {books.length} is {books.reduce((total, book) => total+book.price, 0)}
    //         </div>
    //     </div>
    // </div>

        <aside>
            <Link to="/main" style={{marginRight: "20px"}}>Dashboard</Link>
            <Link to="/" style={{marginRight: "20px"}}>Login</Link>
            <Link to="/office" style={{marginRight: "20px"}}>Office</Link>
        </aside>
    
  )
}

export default LibraryHeader