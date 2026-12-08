import { useEffect, useRef } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { reset } from '../store/navigateSlice'
import { useAppDispatch, useAppSelector } from '../store/store'
import { reloadIfStale } from '../utils/frontendBuild'

export function useNavigateEffect() {
  const dispatch = useAppDispatch()
  const navigate = useNavigate()
  const location = useLocation()
  const pathname = useAppSelector((state) => state.ui.uiNavigation.pathname)
  const shouldReplace = useAppSelector((state) => state.ui.uiNavigation.replace)
  const shownPathname = useRef(location.pathname)

  // A tab on another build than the server's reloads at a route change, never at its page load
  useEffect(() => {
    if (shownPathname.current !== location.pathname) {
      shownPathname.current = location.pathname
      void reloadIfStale()
    }
  }, [location.pathname])

  useEffect(() => {
    if (pathname) {
      if (shouldReplace) {
        const from = location.state?.from ?? ''
        if (from === pathname) {
          navigate(-1)
        } else {
          navigate(pathname, { replace: true })
        }
      } else {
        navigate(pathname, { state: { from: window.location.pathname } })
      }
      dispatch(reset())
    }
  }, [dispatch, shouldReplace, pathname, navigate, location.state?.from])
}
