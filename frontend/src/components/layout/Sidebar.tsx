import { useMemo } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  Drawer,
  List,
  ListItem,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Toolbar,
  Box,
  Divider,
  Typography,
} from '@mui/material';
import { useI18n } from '../../i18n/I18nContext';
import {
  Dashboard as DashboardIcon,
  Business as BusinessIcon,
  School as SchoolIcon,
  VerifiedUser as VerifiedUserIcon,
  ViewModule as ViewModuleIcon,
  Inventory as InventoryIcon,
  Event as EventIcon,
  People as PeopleIcon,
  CalendarMonth as CalendarIcon,
  DateRange as DateRangeIcon,
  Assignment as AssignmentIcon,
  MeetingRoom as MeetingIcon,
  Settings as SettingsIcon,
} from '@mui/icons-material';

interface SidebarProps {
  DRAWER_WIDTH: number;
  mobileOpen: boolean;
  onClose: () => void;
}

export default function Sidebar({ DRAWER_WIDTH, mobileOpen, onClose }: SidebarProps) {
  const location = useLocation();
  const navigate = useNavigate();
  const { t } = useI18n();

  const menuItems = useMemo(() => [
    { text: t.nav.dashboard, icon: <DashboardIcon />, path: '/' },
    { text: t.nav.departments, icon: <BusinessIcon />, path: '/departments' },
    { text: t.nav.programs, icon: <SchoolIcon />, path: '/programs' },
    { text: t.nav.accreditations, icon: <VerifiedUserIcon />, path: '/accreditations' },
    { text: t.nav.modules, icon: <ViewModuleIcon />, path: '/modules' },
    { text: t.nav.elements, icon: <InventoryIcon />, path: '/elements' },
    { text: t.nav.activities, icon: <EventIcon />, path: '/activities' },
    { text: t.nav.teachers, icon: <PeopleIcon />, path: '/teachers' },
    { text: t.nav.academicYears, icon: <CalendarIcon />, path: '/academic-years' },
    { text: t.nav.periods, icon: <DateRangeIcon />, path: '/periods' },
    { text: t.nav.assignments, icon: <AssignmentIcon />, path: '/assignments' },
    { text: t.nav.meetings, icon: <MeetingIcon />, path: '/meetings' },
  ], [t]);

  const bottomMenuItems = useMemo(() => [
    { text: t.nav.settings, icon: <SettingsIcon />, path: '/settings' },
  ], [t]);

  const handleNavigation = (path: string) => {
    navigate(path);
    onClose();
  };

  const drawerContent = (
    <Box sx={{ display: 'flex', flexDirection: 'column', height: '100%' }}>
      <Toolbar>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <SchoolIcon color="primary" sx={{ fontSize: 32 }} />
          <Typography variant="h6" noWrap component="div" fontWeight="bold">
            SmartCampus
          </Typography>
        </Box>
      </Toolbar>
      <Divider />
      <List sx={{ flexGrow: 1, px: 1 }}>
        {menuItems.map((item) => {
          const isActive = location.pathname === item.path;
          return (
            <ListItem key={item.text} disablePadding sx={{ mb: 0.5 }}>
              <ListItemButton
                selected={isActive}
                onClick={() => handleNavigation(item.path)}
                sx={{
                  borderRadius: 1,
                  '&.Mui-selected': {
                    bgcolor: 'primary.main',
                    color: 'white',
                    '&:hover': {
                      bgcolor: 'primary.dark',
                    },
                    '& .MuiListItemIcon-root': {
                      color: 'white',
                    },
                  },
                }}
              >
                <ListItemIcon
                  sx={{
                    minWidth: 40,
                    color: isActive ? 'inherit' : 'text.secondary',
                  }}
                >
                  {item.icon}
                </ListItemIcon>
                <ListItemText primary={item.text} />
              </ListItemButton>
            </ListItem>
          );
        })}
      </List>
      <Divider />
      <List sx={{ px: 1, pb: 1 }}>
        {bottomMenuItems.map((item) => {
          const isActive = location.pathname === item.path;
          return (
            <ListItem key={item.text} disablePadding>
              <ListItemButton
                selected={isActive}
                onClick={() => handleNavigation(item.path)}
                sx={{
                  borderRadius: 1,
                  '&.Mui-selected': {
                    bgcolor: 'primary.main',
                    color: 'white',
                    '&:hover': {
                      bgcolor: 'primary.dark',
                    },
                    '& .MuiListItemIcon-root': {
                      color: 'white',
                    },
                  },
                }}
              >
                <ListItemIcon
                  sx={{
                    minWidth: 40,
                    color: isActive ? 'inherit' : 'text.secondary',
                  }}
                >
                  {item.icon}
                </ListItemIcon>
                <ListItemText primary={item.text} />
              </ListItemButton>
            </ListItem>
          );
        })}
      </List>
    </Box>
  );

  return (
    <>
      {/* Mobile drawer */}
      <Drawer
        variant="temporary"
        open={mobileOpen}
        onClose={onClose}
        ModalProps={{ keepMounted: true }}
        sx={{
          display: { xs: 'block', sm: 'none' },
          '& .MuiDrawer-paper': {
            boxSizing: 'border-box',
            width: DRAWER_WIDTH,
          },
        }}
      >
        {drawerContent}
      </Drawer>
      {/* Desktop drawer */}
      <Drawer
        variant="permanent"
        sx={{
          display: { xs: 'none', sm: 'block' },
          '& .MuiDrawer-paper': {
            boxSizing: 'border-box',
            width: DRAWER_WIDTH,
            borderRight: '1px solid',
            borderColor: 'divider',
          },
        }}
        open
      >
        {drawerContent}
      </Drawer>
    </>
  );
}
