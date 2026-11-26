import { useState } from "react";
import LibraryButton from "./LibraryButton";
import LibraryHeader from "./LibraryHeader";


function LibraryMain(){

    const [count, setCount] = useState(0);

    function incrementNumber(){
        setCount(count + 1);
        console.log("This is the increment value"+count);
    }

    return(
     <div>
        <LibraryHeader />
        <main>
        <h2>Welcoming Page</h2>
        <LibraryButton buttonLabel= 'Increment' buttonAction={incrementNumber}></LibraryButton>
        <div>Increment value is {count}</div>

     </main>

     </div>   
    )
}
export default LibraryMain