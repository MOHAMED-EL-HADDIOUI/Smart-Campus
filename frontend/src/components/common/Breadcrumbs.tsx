import { Link as RouterLink, useLocation } from 'react-router-dom';
import { Breadcrumbs as MuiBreadcrumbs, Link, Typography } from '@mui/material';

const routeNameMap: Record<string, string> = {
  departments: 'Departments',
  programs: 'Programs',
  accreditations: 'Accreditations',
  modules: 'Modules',
  elements: 'Elements',
  activities: 'Activities',
  teachers: 'Teachers',
  'academic-years': 'Academic Years',
  periods: 'Periods',
  assignments: 'Assignments',
  meetings: 'Meetings',
  calendar: 'Calendar',
  settings: 'Settings',
  profile: 'Profile',
};

export default function Breadcrumbs() {
  const location = useLocation();
  const pathnames = location.pathname.split('/').filter((x) => x);

  if (pathnames.length === 0) return null;

  return (
    <MuiBreadcrumbs sx={{ mb: 2 }}>
      <Link component={RouterLink} to="/" underline="hover" color="inherit">
        Home
      </Link>
      {pathnames.map((name, index) => {
        const routeTo = `/${pathnames.slice(0, index + 1).join('/')}`;
        const isLast = index === pathnames.length - 1;
        return isLast ? (
          <Typography key={name} color="text.primary">
            {routeNameMap[name] || name}
          </Typography>
        ) : (
          <Link key={name} component={RouterLink} to={routeTo} underline="hover" color="inherit">
            {routeNameMap[name] || name}
          </Link>
        );
      })}
    </MuiBreadcrumbs>
  );
}