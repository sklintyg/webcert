import { useLogout } from '../hooks/useLogout'

/** The avatar menu's "Logga ut", by the user's logout link; nothing without it. */
const Logout = () => {
  const { logout, link } = useLogout()

  if (!link) {
    return null
  }

  return (
    <button type="button" className="ids-link ids-link--icon" onClick={logout}>
      <span className="ids-icon-log-out ids-icon--text-start" aria-hidden="true" />
      {link.name}
    </button>
  )
}

export default Logout
