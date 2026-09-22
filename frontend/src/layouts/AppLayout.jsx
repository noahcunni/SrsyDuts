import { Outlet } from "react-router";
import AppNavbar from "../components/navbar/AppNavbar";
import styles from './AppLayout.module.css';

/**
 * AppNavbar is only accessible for logged in users. 
 * Used anytime after user is logged in. 
 */
function AppLayout() {
    return(
        <div className={styles.layout}>
            <AppNavbar />
            <Outlet />
        </div>
    );
}

export default AppLayout