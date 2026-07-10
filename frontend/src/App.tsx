import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './contexts/AuthContext';
import DashboardLayout from './components/layout/DashboardLayout';
import LoginPage from './pages/login/LoginPage';
import DashboardPage from './pages/dashboard/DashboardPage';
import DepartmentsPage from './pages/departments/DepartmentsPage';
import ProgramsPage from './pages/programs/ProgramsPage';
import AccreditationsPage from './pages/accreditations/AccreditationsPage';
import ModulesPage from './pages/modules/ModulesPage';
import ElementsPage from './pages/elements/ElementsPage';
import ActivitiesPage from './pages/activities/ActivitiesPage';
import TeachersPage from './pages/teachers/TeachersPage';
import AcademicYearsPage from './pages/academic-years/AcademicYearsPage';
import PeriodsPage from './pages/periods/PeriodsPage';
import AssignmentsPage from './pages/assignments/AssignmentsPage';
import MeetingsPage from './pages/meetings/MeetingsPage';
import CalendarPage from './pages/calendar/CalendarPage';
import SettingsPage from './pages/settings/SettingsPage';
import ProfilePage from './pages/profile/ProfilePage';
import NotFoundPage from './pages/not-found/NotFoundPage';
import LoadingSpinner from './components/common/LoadingSpinner';

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { user, isLoading } = useAuth();

  if (isLoading) {
    return <LoadingSpinner />;
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  return <>{children}</>;
}

export default function App() {
  const { isLoading } = useAuth();

  if (isLoading) {
    return <LoadingSpinner fullScreen />;
  }

  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <DashboardLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<DashboardPage />} />
        <Route path="departments" element={<DepartmentsPage />} />
        <Route path="programs" element={<ProgramsPage />} />
        <Route path="accreditations" element={<AccreditationsPage />} />
        <Route path="modules" element={<ModulesPage />} />
        <Route path="elements" element={<ElementsPage />} />
        <Route path="activities" element={<ActivitiesPage />} />
        <Route path="teachers" element={<TeachersPage />} />
        <Route path="academic-years" element={<AcademicYearsPage />} />
        <Route path="periods" element={<PeriodsPage />} />
        <Route path="assignments" element={<AssignmentsPage />} />
        <Route path="meetings" element={<MeetingsPage />} />
        <Route path="calendar" element={<CalendarPage />} />
        <Route path="settings" element={<SettingsPage />} />
        <Route path="profile" element={<ProfilePage />} />
      </Route>
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
