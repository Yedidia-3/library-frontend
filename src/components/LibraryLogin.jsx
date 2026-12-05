import { useState } from 'react'
import LibraryButton from './LibraryButton'
import { useNavigate } from 'react-router';

function LibraryLogin() {
  const [userName, setUserName] = useState("");
  const [password, setPassword] = useState("");
  const [email, setEmial] = useState("");
  const [studentId, setStudentId] = useState("");
  const [hasAccount, setHasAnAccount] = useState(true);

  const navigate = useNavigate();

  function loginCheck() {
    if (userName === "admin" && password === "12345") {
      navigate("/main");
    } else {
      alert("Invalid user name or password");
    }
  }

  function navigateBetweenLoginAndSignUp() {
    setHasAnAccount(!hasAccount);
  }

  const cardClass =
    "mx-auto mt-24 max-w-md border-4 border-black bg-white p-6 text-left shadow-[8px_8px_0_0_#000]";
  const fieldClass = "mb-4 block";
  const inputClass = "mt-1 w-full border-4 border-black px-3 py-2 font-bold outline-none";

  return (
    <>
      {hasAccount ? (
        <div className={cardClass}>
          <h1 className="mb-6 text-center text-5xl font-black uppercase">Sign In</h1>
          <label className={fieldClass}>
            UserName:
            <input
              type="text"
              className={inputClass}
              placeholder="Enter your username"
              onChange={e => setUserName(e.target.value)}
            />
          </label>
          <label className={fieldClass}>
            Password:
            <input
              type="password"
              className={inputClass}
              onChange={e => setPassword(e.target.value)}
            />
          </label>
          <div className="mt-2 flex flex-col items-start gap-4">
            <LibraryButton buttonLabel="LOGIN" buttonAction={loginCheck} />
            <LibraryButton buttonAction={navigateBetweenLoginAndSignUp} buttonLabel="Don't you have an account?" />
          </div>
        </div>
      ) : (
        <div className={cardClass}>
          <h1 className="mb-6 text-center text-5xl font-black uppercase">Sign Up</h1>
          <label className={fieldClass}>
            Student ID:
            <input
              type="text"
              className={inputClass}
              placeholder="Enter your student ID"
              onChange={e => setStudentId(e.target.value)}
            />
          </label>
          <label className={fieldClass}>
            Email:
            <input
              type="email"
              className={inputClass}
              onChange={e => setEmial(e.target.value)}
            />
          </label>
          <label className={fieldClass}>
            Password:
            <input
              type="password"
              className={inputClass}
              onChange={e => setPassword(e.target.value)}
            />
          </label>
          <div className="mt-2 flex flex-col items-start gap-4">
            <LibraryButton buttonLabel="Create Account" buttonAction={loginCheck} />
            <LibraryButton buttonAction={navigateBetweenLoginAndSignUp} buttonLabel="Already have an account?" />
          </div>
        </div>
      )}
    </>
  )
}

export default LibraryLogin
