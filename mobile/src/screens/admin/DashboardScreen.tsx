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

export default function AdminDashboardScreen() {
  const theme = useTheme();
  const { user } = useAuthStore();
  const [refreshing, setRefreshing] = React.useState(false);

  const { data: dashboard, refetch } = useQuery({
    queryKey: ['adminDashboard'],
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
          <Title>Admin Dashboard</Title>
          <Paragraph>Overview of your organization</Paragraph>
        </Card.Content>
      </Card>

      {/* Quick Stats */}
      <View style={styles.statsContainer}>
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.primaryContainer }]}>
          <Ionicons name="people" size={24} color={theme.colors.primary} />
          <Text style={styles.statValue}>2,450</Text>
          <Text style={styles.statLabel}>Users</Text>
        </Surface>
        
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.secondaryContainer }]}>
          <Ionicons name="school" size={24} color={theme.colors.secondary} />
          <Text style={styles.statValue}>156</Text>
          <Text style={styles.statLabel}>Students</Text>
        </Surface>
        
        <Surface style={[styles.statCard, { backgroundColor: theme.colors.tertiaryContainer }]}>
          <Ionicons name="book" size={24} color={theme.colors.tertiary} />
          <Text style={styles.statValue}>45</Text>
          <Text style={styles.statLabel}>Courses</Text>
        </Surface>
      </View>

      {/* System Status */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>System Status</Title>
          <View style={styles.listItem}>
            <Ionicons name="checkmark-circle" size={20} color="#4caf50" />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Platform</Text>
              <Text style={styles.listSubtitle}>Operational</Text>
            </View>
          </View>
          <View style={styles.listItem}>
            <Ionicons name="checkmark-circle" size={20} color="#4caf50" />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>AI Services</Text>
              <Text style={styles.listSubtitle}>Operational</Text>
            </View>
          </View>
          <View style={styles.listItem}>
            <Ionicons name="checkmark-circle" size={20} color="#4caf50" />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>API</Text>
              <Text style={styles.listSubtitle}>Operational</Text>
            </View>
          </View>
        </Card.Content>
      </Card>

      {/* Recent Activity */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>Recent Activity</Title>
          <View style={styles.listItem}>
            <Ionicons name="person-add" size={20} color={theme.colors.primary} />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>New User Registered</Text>
              <Text style={styles.listSubtitle}>john.doe@university.edu • 2 hours ago</Text>
            </View>
          </View>
          <View style={styles.listItem}>
            <Ionicons name="card" size={20} color={theme.colors.primary} />
            <View style={styles.listContent}>
              <Text style={styles.listTitle}>Payment Received</Text>
              <Text style={styles.listSubtitle}>$1,499.00 • 5 hours ago</Text>
            </View>
          </View>
        </Card.Content>
      </Card>

      {/* Quick Actions */}
      <Card style={styles.card}>
        <Card.Content>
          <Title>Quick Actions</Title>
          <View style={styles.actionsContainer}>
            <Button mode="outlined" icon="account-plus">Add User</Button>
            <Button mode="outlined" icon="file-document">View Reports</Button>
            <Button mode="outlined" icon="settings">Settings</Button>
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
