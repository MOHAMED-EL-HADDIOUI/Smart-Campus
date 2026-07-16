import React from 'react';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { Ionicons } from '@expo/vector-icons';

import { useAuthStore } from '../stores/authStore';
import LoadingScreen from '../screens/LoadingScreen';
import LoginScreen from '../screens/LoginScreen';

// Student screens
import StudentDashboard from '../screens/student/DashboardScreen';
import StudentTimetable from '../screens/student/TimetableScreen';
import StudentCourses from '../screens/student/CoursesScreen';
import StudentGrades from '../screens/student/GradesScreen';
import StudentProfile from '../screens/student/ProfileScreen';
import StudentCopilot from '../screens/student/CopilotScreen';

// Professor screens
import ProfessorDashboard from '../screens/professor/DashboardScreen';
import ProfessorSchedule from '../screens/professor/ScheduleScreen';
import ProfessorStudents from '../screens/professor/StudentsScreen';
import ProfessorGrades from '../screens/professor/GradesScreen';
import ProfessorCopilot from '../screens/professor/CopilotScreen';

// Administrator screens
import AdminDashboard from '../screens/admin/DashboardScreen';
import AdminUsers from '../screens/admin/UsersScreen';
import AdminBilling from '../screens/admin/BillingScreen';
import AdminCopilot from '../screens/admin/CopilotScreen';

const Stack = createNativeStackNavigator();
const Tab = createBottomTabNavigator();

// Student Tab Navigator
function StudentTabs() {
  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        tabBarIcon: ({ focused, color, size }) => {
          let iconName: keyof typeof Ionicons.glyphMap;
          
          switch (route.name) {
            case 'Dashboard':
              iconName = focused ? 'home' : 'home-outline';
              break;
            case 'Timetable':
              iconName = focused ? 'calendar' : 'calendar-outline';
              break;
            case 'Courses':
              iconName = focused ? 'book' : 'book-outline';
              break;
            case 'Copilot':
              iconName = focused ? 'chatbubble' : 'chatbubble-outline';
              break;
            case 'Profile':
              iconName = focused ? 'person' : 'person-outline';
              break;
            default:
              iconName = 'ellipse';
          }
          
          return <Ionicons name={iconName} size={size} color={color} />;
        },
        tabBarActiveTintColor: '#1976d2',
        tabBarInactiveTintColor: 'gray',
      })}
    >
      <Tab.Screen name="Dashboard" component={StudentDashboard} />
      <Tab.Screen name="Timetable" component={StudentTimetable} />
      <Tab.Screen name="Courses" component={StudentCourses} />
      <Tab.Screen name="Copilot" component={StudentCopilot} />
      <Tab.Screen name="Profile" component={StudentProfile} />
    </Tab.Navigator>
  );
}

// Professor Tab Navigator
function ProfessorTabs() {
  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        tabBarIcon: ({ focused, color, size }) => {
          let iconName: keyof typeof Ionicons.glyphMap;
          
          switch (route.name) {
            case 'Dashboard':
              iconName = focused ? 'home' : 'home-outline';
              break;
            case 'Schedule':
              iconName = focused ? 'calendar' : 'calendar-outline';
              break;
            case 'Students':
              iconName = focused ? 'people' : 'people-outline';
              break;
            case 'Copilot':
              iconName = focused ? 'chatbubble' : 'chatbubble-outline';
              break;
            default:
              iconName = 'ellipse';
          }
          
          return <Ionicons name={iconName} size={size} color={color} />;
        },
        tabBarActiveTintColor: '#1976d2',
        tabBarInactiveTintColor: 'gray',
      })}
    >
      <Tab.Screen name="Dashboard" component={ProfessorDashboard} />
      <Tab.Screen name="Schedule" component={ProfessorSchedule} />
      <Tab.Screen name="Students" component={ProfessorStudents} />
      <Tab.Screen name="Copilot" component={ProfessorCopilot} />
    </Tab.Navigator>
  );
}

// Admin Tab Navigator
function AdminTabs() {
  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        tabBarIcon: ({ focused, color, size }) => {
          let iconName: keyof typeof Ionicons.glyphMap;
          
          switch (route.name) {
            case 'Dashboard':
              iconName = focused ? 'home' : 'home-outline';
              break;
            case 'Users':
              iconName = focused ? 'people' : 'people-outline';
              break;
            case 'Billing':
              iconName = focused ? 'card' : 'card-outline';
              break;
            case 'Copilot':
              iconName = focused ? 'chatbubble' : 'chatbubble-outline';
              break;
            default:
              iconName = 'ellipse';
          }
          
          return <Ionicons name={iconName} size={size} color={color} />;
        },
        tabBarActiveTintColor: '#1976d2',
        tabBarInactiveTintColor: 'gray',
      })}
    >
      <Tab.Screen name="Dashboard" component={AdminDashboard} />
      <Tab.Screen name="Users" component={AdminUsers} />
      <Tab.Screen name="Billing" component={AdminBilling} />
      <Tab.Screen name="Copilot" component={AdminCopilot} />
    </Tab.Navigator>
  );
}

export default function AppNavigator() {
  const { isAuthenticated, isLoading, user } = useAuthStore();

  if (isLoading) {
    return <LoadingScreen />;
  }

  return (
    <NavigationContainer>
      <Stack.Navigator screenOptions={{ headerShown: false }}>
        {!isAuthenticated ? (
          <Stack.Screen name="Login" component={LoginScreen} />
        ) : (
          <>
            {user?.role === 'STUDENT' && (
              <Stack.Screen name="StudentTabs" component={StudentTabs} />
            )}
            {user?.role === 'PROFESSOR' && (
              <Stack.Screen name="ProfessorTabs" component={ProfessorTabs} />
            )}
            {(user?.role === 'ADMIN' || user?.role === 'SUPER_ADMIN') && (
              <Stack.Screen name="AdminTabs" component={AdminTabs} />
            )}
          </>
        )}
      </Stack.Navigator>
    </NavigationContainer>
  );
}
