import { useQuery } from '@tanstack/react-query';
import {
  Alert,
  Box,
  Grid,
  Card,
  CardContent,
  Typography,
  List,
  ListItem,
  ListItemText,
  ListItemAvatar,
  Avatar,
  useTheme,
} from '@mui/material';
import {
  Business as BusinessIcon,
  School as SchoolIcon,
  ViewModule as ModuleIcon,
  People as PeopleIcon,
  VerifiedUser as AccreditationIcon,
  Event as EventIcon,
} from '@mui/icons-material';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  LineChart,
  Line,
  PieChart,
  Pie,
  Cell,
} from 'recharts';
import { dashboardApi } from '../../api/endpoints';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { useI18n } from '../../i18n/I18nContext';

export default function DashboardPage() {
  const theme = useTheme();
  const { t } = useI18n();

  const CHART_COLORS = [
    theme.palette.primary.main,
    theme.palette.success.main,
    theme.palette.warning.main,
    theme.palette.error.main,
    theme.palette.secondary.main,
    theme.palette.info.main,
  ];
  const { data: stats, isLoading, error } = useQuery({
    queryKey: ['dashboard-stats'],
    queryFn: dashboardApi.getStats,
  });

  if (isLoading) {
    return <LoadingSpinner />;
  }

  if (error) {
    return <Alert severity="error">Failed to load dashboard data</Alert>;
  }

  const statCards = [
    { title: t.nav.departments, value: stats?.totalDepartments || 0, icon: <BusinessIcon />, color: theme.palette.primary.main },
    { title: t.nav.programs, value: stats?.totalPrograms || 0, icon: <SchoolIcon />, color: theme.palette.success.main },
    { title: t.nav.modules, value: stats?.totalModules || 0, icon: <ModuleIcon />, color: theme.palette.warning.main },
    { title: t.nav.teachers, value: stats?.totalTeachers || 0, icon: <PeopleIcon />, color: theme.palette.secondary.main },
    { title: t.nav.accreditations, value: stats?.activeAccreditations || 0, icon: <AccreditationIcon />, color: theme.palette.info.main },
    { title: t.dashboard.upcomingActivities, value: stats?.upcomingActivities || 0, icon: <EventIcon />, color: theme.palette.error.main },
  ];

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight="bold">
        Dashboard
      </Typography>
      <Typography variant="body1" color="text.secondary" sx={{ mb: 4 }}>
        {t.dashboard.welcome}
      </Typography>

      <Grid container spacing={3}>
        {statCards.map((card) => (
          <Grid item xs={12} sm={6} md={4} key={card.title}>
            <Card sx={{ height: '100%' }}>
              <CardContent sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                <Avatar
                  sx={{
                    bgcolor: `${card.color}15`,
                    color: card.color,
                    width: 56,
                    height: 56,
                  }}
                >
                  {card.icon}
                </Avatar>
                <Box>
                  <Typography variant="h4" fontWeight="bold">
                    {card.value}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {card.title}
                  </Typography>
                </Box>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>

      <Grid container spacing={3} sx={{ mt: 2 }}>
        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                {t.dashboard.monthlyTrends}
              </Typography>
              <ResponsiveContainer width="100%" height={300}>
                <LineChart data={stats?.monthlyTrends || []}>
                  <CartesianGrid strokeDasharray="3 3" stroke={theme.palette.divider} />
                  <XAxis dataKey="month" stroke={theme.palette.text.secondary} />
                  <YAxis stroke={theme.palette.text.secondary} />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: theme.palette.background.paper,
                      border: `1px solid ${theme.palette.divider}`,
                      borderRadius: 8,
                    }}
                  />
                  <Line
                    type="monotone"
                    dataKey="activities"
                    stroke={theme.palette.primary.main}
                    strokeWidth={2}
                    dot={{ r: 4 }}
                    name="Activities"
                  />
                  <Line
                    type="monotone"
                    dataKey="meetings"
                    stroke={theme.palette.success.main}
                    strokeWidth={2}
                    dot={{ r: 4 }}
                    name="Meetings"
                  />
                </LineChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={4}>
          <Card sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                {t.dashboard.departmentDistribution}
              </Typography>
              <ResponsiveContainer width="100%" height={300}>
                <PieChart>
                  <Pie
                    data={stats?.departmentStats || []}
                    cx="50%"
                    cy="50%"
                    innerRadius={60}
                    outerRadius={100}
                    dataKey="count"
                    nameKey="name"
                    label={({ name, percent }) => `${name} (${(percent * 100).toFixed(0)}%)`}
                  >
                    {(stats?.departmentStats || []).map((_entry, index) => (
                      <Cell key={`cell-${index}`} fill={CHART_COLORS[index % CHART_COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={6}>
          <Card sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                {t.dashboard.activitiesByMonth}
              </Typography>
              <ResponsiveContainer width="100%" height={300}>
                <BarChart data={stats?.monthlyTrends || []}>
                  <CartesianGrid strokeDasharray="3 3" stroke={theme.palette.divider} />
                  <XAxis dataKey="month" stroke={theme.palette.text.secondary} />
                  <YAxis stroke={theme.palette.text.secondary} />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: theme.palette.background.paper,
                      border: `1px solid ${theme.palette.divider}`,
                      borderRadius: 8,
                    }}
                  />
                  <Bar dataKey="activities" fill={theme.palette.primary.main} radius={[4, 4, 0, 0]} name="Activities" />
                  <Bar dataKey="meetings" fill={theme.palette.success.main} radius={[4, 4, 0, 0]} name="Meetings" />
                </BarChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={6}>
          <Card sx={{ height: '100%' }}>
            <CardContent>
              {/* Recent Activities Section - TODO: Add proper data source */}
              <Typography variant="h6" gutterBottom>
                {t.dashboard.recentActivities}
              </Typography>
              <List dense>
                {(stats?.monthlyTrends || []).slice(0, 5).map((trend) => (
                  <ListItem key={trend.month} divider>
                    <ListItemAvatar>
                      <Avatar sx={{ bgcolor: 'primary.light' }}>
                        <EventIcon />
                      </Avatar>
                    </ListItemAvatar>
                    <ListItemText
                      primary={trend.month}
                      secondary={trend.month}
                      // TODO: Add proper recent activities data
                    />
                  </ListItem>
                ))}
              </List>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
}
