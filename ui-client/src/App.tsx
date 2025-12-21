import { Routes, Route, Navigate, useLocation } from 'react-router-dom';
import { AuthProvider } from '@/context/AuthContext';
import { ThemeProvider } from '@/context/ThemeContext';
import LoginPage from '@/pages/auth/LoginPage';
import RegisterPage from '@/pages/auth/RegisterPage';
import MarketPage from '@/pages/market/MarketPage';
import AssetDetailsPage from '@/pages/market/AssetDetailsPage';
import DashboardPage from '@/pages/dashboard/DashboardPage';
import { Layout } from '@/layouts/Layout';
import { AnimatePresence } from 'framer-motion';
import { PageTransition } from '@/components/layout/PageTransition';

function AnimatedRoutes() {
  const location = useLocation();

  return (
    <AnimatePresence mode="wait">
      <Routes location={location} key={location.pathname}>
        <Route path="/login" element={
          <PageTransition>
            <LoginPage />
          </PageTransition>
        } />
        <Route path="/register" element={
          <PageTransition>
            <RegisterPage />
          </PageTransition>
        } />

        <Route path="/" element={<Navigate to="/market" replace />} />

        <Route path="/market" element={
          <Layout requireAuth={true}>
            <PageTransition>
              <MarketPage />
            </PageTransition>
          </Layout>
        } />

        <Route path="/market/:symbol" element={
          <Layout requireAuth={true}>
            <PageTransition>
              <AssetDetailsPage />
            </PageTransition>
          </Layout>
        } />

        <Route path="/alerts" element={
          <Layout requireAuth={true}>
            <PageTransition>
              <DashboardPage />
            </PageTransition>
          </Layout>
        } />
      </Routes>
    </AnimatePresence>
  );
}

function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <AnimatedRoutes />
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
