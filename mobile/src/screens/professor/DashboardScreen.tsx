import React from 'react';
import {
  View,
  ScrollView,
  StyleSheet,
  RefreshControl,
} from 'react-native';
import {
  Card,
  Title,
  Paragraph,
  Text,
  Surface,
  useTheme,
  Button,
} from 'react-native-paper';
import { Ionicons } from '@expo/vector-icons';
import { useQuery } from '@tanstack/react-query';
import apiClient from '../../api/apiClient';
import { useAuthStore } from '../../stores/authStore';

export default function ProfessorDashboardScreen() {
  const theme = useTheme();
  const { user } = useAuthStore();
  const [refreshing, setRefreshing] = React.useState(false);

  const { data: dashboard, refetch } = useQuery({
    queryKey: ['professorDashboard'],
    queryFn: () => apiClient.get(`/v1/portal/dashboard/${user?.organizationId}`),
  });

  const onRefresh = async () => {
    setRefreshing(true);
    await refetch();
    setRefreshing(false);
  };

  return (
    <ScrollView
      style={styles.container}
      refreshControl={
        <RefreshControl refreshing={refreshing} onRefresh={onRefresh} />
      }
    >
      {/* Welcome Card */}
      <Card style={styles.welcomeCard}>
        <Card.Content>
          <Title>Welcome, Prof. {user?.name || 'Professor'}</Title>
          <Paragraph>Here's your teaching overview</Paragraph>
        </Card.Content>
      </Card>

      {/* Quick Stats */}
      <View style={styles.statsContainer}>
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.primaryContainer }]}>
          <Ionicons name="people" size={24} color={theme.colors.primary} />
          <Text style={styles.statValue}>156</Text>
          <Text style={styles.statLabel}>Students</Text>
        </Surface>
        
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.secondaryContainer }]}>
          <Ionicons name="book" size={24} color={theme.colors.secondary} />
          <Text style={styles.statValue}>4</Text>
          <Text style={styles.statLabel}>Courses</Text>
        </Surface>
        
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.tertiaryContainer }]}>
          <Ionicons name="document-text" size={24} color={theme.colors.tertiary} />
          <Text style={styles.statValue}>12</Text>
          <Text style={styles.statLabel}>Pending</Text>
        </Surface>
      </View>

      {/* Today's Schedule */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>Today's Schedule</Title>
          <View style={styles.listItem}>
            <Ionicons name="time" size={20} color={theme.colors.primary} />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Data Structures</Text>
              <Text style={styles.listSubtitle}>Room 301 • 9:00 AM - 10:30 AM</Text>
            </View>
            <Button mode="outlined" compact>Start</Button>
          </View>
          <View style={styles.listItem}>
            <Ionicons name="time" size={20} color={theme.colors.primary} />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Algorithms</Text>
              <Text style={styles.listSubtitle}>Room 205 • 2:00 PM - 3:30 PM</Text>
            </View>
            <Button mode="outlined" compact>Start</Button>
          </View>
        </Card.Content>
      </Card>

      {/* Pending Grades */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>Pending Grades</Title>
          <View style={styles.listItem}>
            <Ionicons name="alert-circle" size={20} color={theme.colors.error} />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Midterm Exam</Text>
              <Text style={styles.listSubtitle}>45 submissions to grade</Text>
            </View>
            <Button mode="contained" compact>Grade</Button>
          </View>
        </Card.Content>
      </Card>

      {/* Quick Actions */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>Quick Actions</Title>
          <View style={styles.actionsContainer}>
            <Button mode="outlined" icon="account-plus">Take Attendance</Button>
            <Button mode="outlined" icon="file-document">Create Assignment</Button>
            <Button mode="outlined" icon="message">Send Announcement</Button>
          </View>
        </Card.Content>
      </Card>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  welcomeCard: {
    margin: 16,
    marginBottom: 8,
  },
  statsContainer: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    marginBottom: 16,
  },
  statCard: {
    flex: 1,
    alignItems: 'center',
    padding: 16,
    marginHorizontal: 4,
    borderRadius: 12,
  },
  statValue: {
    fontSize: 24,
    fontWeight: 'bold',
    marginTop: 8,
  },
  statLabel: {
    fontSize: 12,
    color: '#666',
  },
  card: {
    marginHorizontal: 16,
    marginBottom: 16,
  },
  listItem: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#eee',
  },
  listContent: {
    marginLeft: 12,
    flex: 1,
  },
  listTitle: {
    fontSize: 16,
    fontWeight: '500',
  },
  listSubtitle: {
    fontSize: 14,
    color: '#666',
  },
  actionsContainer: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
    marginTop: 8,
  },
});
