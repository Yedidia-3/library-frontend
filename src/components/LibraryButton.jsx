

function LibraryButton({buttonLabel, buttonAction}){

   return( 
    <div>
    <div><button onClick={buttonAction}>{buttonLabel}</button></div>
    </div>
   )
}

export default LibraryButton