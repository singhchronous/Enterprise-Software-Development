import { Navigate, Route, Routes } from 'react-router';
import { AuthProvider, useAuth } from './auth/AuthContext.jsx';
import RequireAuth from './auth/RequireAuth.jsx';
import RequireRole from './auth/RequireRole.jsx';
import Layout from './pages/Layout.jsx';
import LoginPage from './pages/LoginPage.jsx';
import NotFound from './pages/NotFound.jsx';
import MySalaryPage from './salary/MySalaryPage.jsx';
import EmployeesPage from './admin/EmployeesPage.jsx';
import EmployeeSalaryPage from './admin/EmployeeSalaryPage.jsx';

/** "/" sends each role to its own start page. */
function Home() {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return <Navigate to={user.role === 'ADMIN' ? '/admin/employees' : '/salary'} replace />;
}

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<Home />} />
          <Route path="login" element={<LoginPage />} />

          {/* Any logged-in employee: own salary (use case 3.5) */}
          <Route element={<RequireAuth />}>
            <Route path="salary" element={<MySalaryPage />} />
          </Route>

          {/* ADMIN only */}
          <Route element={<RequireRole role="ADMIN" />}>
            <Route path="admin/employees" element={<EmployeesPage />} />
            <Route path="admin/employees/:employeeId" element={<EmployeeSalaryPage />} />
          </Route>

          <Route path="*" element={<NotFound />} />
        </Route>
      </Routes>
    </AuthProvider>
  );
}
