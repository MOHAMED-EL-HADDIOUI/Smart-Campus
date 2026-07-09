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
  Chip,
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
import { format } from 'date-fns';

const COLORS = ['#1976d2', '#388e3c', '#f57c00', '#d32f2f', '#7b1fa2', '#00796b'];

export default function DashboardPage() {
  const theme = useTheme();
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
    { title: 'Departments', value: stats?.totalDepartments || 0, icon: <BusinessIcon />, color: '#1976d2' },
    { title: 'Programs', value: stats?.totalPrograms || 0, icon: <SchoolIcon />, color: '#388e3c' },
    { title: 'Modules', value: stats?.totalModules || 0, icon: <ModuleIcon />, color: '#f57c00' },
    { title: 'Teachers', value: stats?.totalTeachers || 0, icon: <PeopleIcon />, color: '#7b1fa2' },
    { title: 'Accreditations', value: stats?.activeAccreditations || 0, icon: <AccreditationIcon />, color: '#00796b' },
    { title: 'Upcoming Activities', value: stats?.upcomingActivities || 0, icon: <EventIcon />, color: '#d32f2f' },
  ];

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight="bold">
        Dashboard
      </Typography>
      <Typography variant="body1" color="text.secondary" sx={{ mb: 4 }}>
        Welcome back! Here's an overview of your campus.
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
                Monthly Trends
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
                    stroke="#1976d2"
                    strokeWidth={2}
                    dot={{ r: 4 }}
                    name="Activities"
                  />
                  <Line
                    type="monotone"
                    dataKey="meetings"
                    stroke="#388e3c"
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
                Department Distribution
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
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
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
                Activities by Month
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
                  <Bar dataKey="activities" fill="#1976d2" radius={[4, 4, 0, 0]} name="Activities" />
                  <Bar dataKey="meetings" fill="#388e3c" radius={[4, 4, 0, 0]} name="Meetings" />
                </BarChart>
              </ResponsiveContainer>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={6}>
          <Card sx={{ height: '100%' }}>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Recent Activities
              </Typography>
              <List dense>
                {(stats?.recentActivities || []).slice(0, 5).map((activity) => (
                  <ListItem key={activity.id} divider>
                    <ListItemAvatar>
                      <Avatar sx={{ bgcolor: 'primary.light' }}>
                        <EventIcon />
                      </Avatar>
                    </ListItemAvatar>
                    <ListItemText
                      primary={activity.title}
                      secondary={
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mt: 0.5 }}>
                          <Typography variant="caption" color="text.secondary">
                            {format(new Date(activity.scheduledDate), 'MMM d, yyyy')}
                          </Typography>
                          <Chip
                            label={activity.status}
                            size="small"
                            color={
                              activity.status === 'COMPLETED'
                                ? 'success'
                                : activity.status === 'CANCELLED'
                                ? 'error'
                                : 'primary'
                            }
                            variant="outlined"
                          />
                        </Box>
                      }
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
