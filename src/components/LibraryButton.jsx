function LibraryButton({ buttonLabel, buttonAction }) {
  return (
    <button
      type="button"
      onClick={buttonAction}
      className="border-4 border-black bg-[#b8ff5a] px-4 py-2 font-black uppercase shadow-[4px_4px_0_0_#000] active:translate-x-1 active:translate-y-1 active:shadow-none"
    >
      {buttonLabel}
    </button>
  )
}

export default LibraryButton
