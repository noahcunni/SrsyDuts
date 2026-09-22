import { Outlet } from 'react-router';
import PublicNavbar from '../components/navbar/PublicNavbar';
import styles from './PublicLayout.module.css';

/**
 * Throws the public navbar at the top and 
 * any children elements under it.
 */
function PublicLayout() {
    return(
        <div className={styles.layout}>
            <PublicNavbar />
            <Outlet />
        </div>
    );
}

export default PublicLayout