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
} from 'react-native-paper';
import { Ionicons } from '@expo/vector-icons';
import { useQuery } from '@tanstack/react-query';
import apiClient from '../../api/apiClient';
import { useAuthStore } from '../../stores/authStore';

export default function DashboardScreen() {
  const theme = useTheme();
  const { user } = useAuthStore();
  const [refreshing, setRefreshing] = React.useState(false);

  const { data: dashboard, refetch } = useQuery({
    queryKey: ['studentDashboard'],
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
          <Title>Welcome, {user?.name || 'Student'}</Title>
          <Paragraph>Here's your academic overview</Paragraph>
        </Card.Content>
      </Card>

      {/* Quick Stats */}
      <View style={styles.statsContainer}>
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.primaryContainer }]}>
          <Ionicons name="book" size={24} color={theme.colors.primary} />
          <Text style={styles.statValue}>12</Text>
          <Text style={styles.statLabel}>Courses</Text>
        </Surface>
        
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.secondaryContainer }]}>
          <Ionicons name="calendar" size={24} color={theme.colors.secondary} />
          <Text style={styles.statValue}>3</Text>
          <Text style={styles.statLabel}>Today</Text>
        </Surface>
        
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.tertiaryContainer }]}>
          <Ionicons name="document-text" size={24} color={theme.colors.tertiary} />
          <Text style={styles.statValue}>5</Text>
          <Text style={styles.statLabel}>Tasks</Text>
        </Surface>
      </View>

      {/* Upcoming Classes */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>Upcoming Classes</Title>
          <View style={styles.listItem}>
            <Ionicons name="time" size={20} color={theme.colors.primary} />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Data Structures</Text>
              <Text style={styles.listSubtitle}>Room 301 • 10:00 AM</Text>
            </View>
          </View>
          <View style={styles.listItem}>
            <Ionicons name="time" size={20} color={theme.colors.primary} />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Algorithms</Text>
              <Text style={styles.listSubtitle}>Room 205 • 2:00 PM</Text>
            </View>
          </View>
        </Card.Content>
      </Card>

      {/* Recent Grades */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>Recent Grades</Title>
          <View style={styles.listItem}>
            <Ionicons name="checkmark-circle" size={20} color="#4caf50" />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Midterm Exam</Text>
              <Text style={styles.listSubtitle}>Database Systems • A</Text>
            </View>
          </View>
          <View style={styles.listItem}>
            <Ionicons name="checkmark-circle" size={20} color="#4caf50" />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Assignment 3</Text>
              <Text style={styles.listSubtitle}>Web Development • B+</Text>
            </View>
          </View>
        </Card.Content>
      </Card>

      {/* Announcements */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>Announcements</Title>
          <View style={styles.listItem}>
            <Ionicons name="megaphone" size={20} color={theme.colors.error} />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Registration Opens</Text>
              <Text style={styles.listSubtitle}>Spring semester registration begins Jan 15</Text>
            </View>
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
});
