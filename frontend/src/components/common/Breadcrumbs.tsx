import { Link as RouterLink, useLocation } from 'react-router-dom';
import { Breadcrumbs as MuiBreadcrumbs, Link, Typography } from '@mui/material';
import { useI18n } from '../../i18n/I18nContext';

export default function Breadcrumbs() {
  const location = useLocation();
  const { t } = useI18n();
  const pathnames = location.pathname.split('/').filter((x) => x);

  if (pathnames.length === 0) return null;

  const routeNameMap: Record<string, string> = {
    departments: t.nav.departments,
    programs: t.nav.programs,
    accreditations: t.nav.accreditations,
    modules: t.nav.modules,
    elements: t.nav.elements,
    activities: t.nav.activities,
    teachers: t.nav.teachers,
    'academic-years': t.nav.academicYears,
    periods: t.nav.periods,
    assignments: t.nav.assignments,
    meetings: t.nav.meetings,
    calendar: t.nav.calendar,
    settings: t.nav.settings,
    profile: t.nav.profile,
  };

  return (
    <MuiBreadcrumbs sx={{ mb: 2 }}>
      <Link component={RouterLink} to="/" underline="hover" color="inherit">
        {t.nav.dashboard}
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
