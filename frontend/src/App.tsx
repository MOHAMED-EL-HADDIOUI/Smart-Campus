import React, { Suspense, lazy } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './contexts/AuthContext';
import ErrorBoundary from './components/common/ErrorBoundary';
import LoadingSpinner from './components/common/LoadingSpinner';

// Lazy load page components for code splitting
const DashboardLayout = lazy(() => import('./components/layout/DashboardLayout'));
const LoginPage = lazy(() => import('./pages/login/LoginPage'));
const RegisterPage = lazy(() => import('./pages/register/RegisterPage'));
const ChangePasswordPage = lazy(() => import('./pages/auth/ChangePasswordPage'));
const DashboardPage = lazy(() => import('./pages/dashboard/DashboardPage'));
const DepartmentsPage = lazy(() => import('./pages/departments/DepartmentsPage'));
const ProgramsPage = lazy(() => import('./pages/programs/ProgramsPage'));
const AccreditationsPage = lazy(() => import('./pages/accreditations/AccreditationsPage'));
const ModulesPage = lazy(() => import('./pages/modules/ModulesPage'));
const ElementsPage = lazy(() => import('./pages/elements/ElementsPage'));
const ActivitiesPage = lazy(() => import('./pages/activities/ActivitiesPage'));
const TeachersPage = lazy(() => import('./pages/teachers/TeachersPage'));
const AcademicYearsPage = lazy(() => import('./pages/academic-years/AcademicYearsPage'));
const PeriodsPage = lazy(() => import('./pages/periods/PeriodsPage'));
const AssignmentsPage = lazy(() => import('./pages/assignments/AssignmentsPage'));
const MeetingsPage = lazy(() => import('./pages/meetings/MeetingsPage'));
const CalendarPage = lazy(() => import('./pages/calendar/CalendarPage'));
const SettingsPage = lazy(() => import('./pages/settings/SettingsPage'));
const ProfilePage = lazy(() => import('./pages/profile/ProfilePage'));
const NotFoundPage = lazy(() => import('./pages/not-found/NotFoundPage'));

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
    <ErrorBoundary>
      <Suspense fallback={<LoadingSpinner fullScreen />}>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/change-password" element={<ChangePasswordPage />} />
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
      </Suspense>
    </ErrorBoundary>
  );
}
