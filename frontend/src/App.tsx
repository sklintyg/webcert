// Webcert's element reset first, IDS after it, so IDS wins where they are equally specific
import './reset.css'
import '@inera/ids-design/styles.css'
import '@inera/ids-design/tokens/themes/1177-admin-tokens.css'
import { useEffect } from 'react'
import 'react-datepicker/dist/react-datepicker.css'
import { createBrowserRouter, RouterProvider } from 'react-router-dom'
import { routes } from './routes'
import { useAppDispatch, useAppSelector } from './store/store'
import { cancelLogout, triggerLogout } from './store/user/userActions'
import { getUser } from './store/user/userSelectors'
import { initateApplication } from './store/welcome/welcomeActions'

/**
 * Created once: a router created on render starts uninitialized for a lazy route, so App's
 * re-render when the user's origin changes would unmount and remount the welcome page.
 */
const router = createBrowserRouter(routes)

function App() {
  const dispatch = useAppDispatch()
  const origin = useAppSelector((state) => getUser(state)?.origin)

  useEffect(() => {
    if (origin == 'DJUPINTEGRATION') {
      const handleWindowBeforeUnload = () => dispatch(triggerLogout())
      window.addEventListener('beforeunload', handleWindowBeforeUnload)
      dispatch(cancelLogout())
      dispatch(initateApplication())
      return () => {
        window.removeEventListener('beforeunload', handleWindowBeforeUnload)
      }
    }
    dispatch(initateApplication())
  }, [dispatch, origin])

  return <RouterProvider router={router} />
}

export default App
