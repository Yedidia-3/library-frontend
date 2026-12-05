function LibraryButton({ buttonLabel, buttonAction }) {
  return (
    <button
      type="button"
      onClick={buttonAction}
      className="border-4 border-navy bg-burgundy px-4 py-2 font-black uppercase text-white shadow-[4px_4px_0_0_#1e3e6d] active:translate-x-1 active:translate-y-1 active:shadow-none"
    >
      {buttonLabel}
    </button>
  )
}

export default LibraryButton
