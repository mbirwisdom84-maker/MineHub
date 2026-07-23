import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  RefreshControl,
  ActivityIndicator,
  TouchableOpacity,
} from 'react-native';
import api from '../../services/api';

export default function AdminDashboardScreen({ navigation }: any) {
  const [analytics, setAnalytics] = useState<any>(null);
  const [flaggedUsers, setFlaggedUsers] = useState<any[]>([]);
  const [disputes, setDisputes] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [activeSection, setActiveSection] = useState<'overview' | 'users' | 'disputes'>('overview');

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      const [analyticsRes, flaggedRes, disputesRes] = await Promise.all([
        api.getAdminAnalytics(),
        api.getFlaggedUsers(),
        api.getDisputes(),
      ]);

      if (analyticsRes.success) setAnalytics(analyticsRes.data);
      if (flaggedRes.success) setFlaggedUsers(flaggedRes.data || []);
      if (disputesRes.success) setDisputes(disputesRes.data);
    } catch (err) {
      console.error('Failed to load admin data', err);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  const onRefresh = () => {
    setRefreshing(true);
    loadDashboard();
  };

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color="#EF4444" />
        <Text style={styles.loadingText}>Loading dashboard...</Text>
      </View>
    );
  }

  const StatCard = ({ title, value, color }: { title: string; value: string | number; color: string }) => (
    <View style={[styles.statCard, { borderLeftColor: color }]}>
      <Text style={styles.statValue}>{value}</Text>
      <Text style={styles.statTitle}>{title}</Text>
    </View>
  );

  return (
    <ScrollView
      style={styles.container}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor="#EF4444" />}
    >
      {/* Navigation Tabs */}
      <View style={styles.tabs}>
        {(['overview', 'users', 'disputes'] as const).map((tab) => (
          <TouchableOpacity
            key={tab}
            style={[styles.tab, activeSection === tab && styles.tabActive]}
            onPress={() => setActiveSection(tab)}
          >
            <Text style={[styles.tabText, activeSection === tab && styles.tabTextActive]}>
              {tab.charAt(0).toUpperCase() + tab.slice(1)}
            </Text>
          </TouchableOpacity>
        ))}
      </View>

      {activeSection === 'overview' && analytics && (
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>📊 Platform Overview</Text>
          <View style={styles.statsGrid}>
            <StatCard title="Total Users" value={analytics.totalUsers || 0} color="#3B82F6" />
            <StatCard title="Total Jobs" value={analytics.totalJobs || 0} color="#F59E0B" />
            <StatCard title="Active Contracts" value={analytics.activeContracts || 0} color="#10B981" />
            <StatCard title="Bids Placed" value={analytics.totalBids || 0} color="#8B5CF6" />
            <StatCard title="Held Escrows" value={analytics.heldEscrows || 0} color="#F97316" />
            <StatCard title="Released Escrows" value={analytics.releasedEscrows || 0} color="#059669" />
          </View>

          {analytics.usersByRole && (
            <View style={styles.roleCard}>
              <Text style={styles.roleTitle}>Users by Role</Text>
              {Object.entries(analytics.usersByRole).map(([role, count]) => (
                <View key={role} style={styles.roleRow}>
                  <Text style={styles.roleName}>{role.replace('_', ' ')}</Text>
                  <Text style={styles.roleCount}>{(count as number).toString()}</Text>
                </View>
              ))}
            </View>
          )}
        </View>
      )}

      {activeSection === 'users' && (
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>🚩 Flagged Users ({flaggedUsers.length})</Text>
          {flaggedUsers.length === 0 ? (
            <Text style={styles.emptyText}>No flagged users</Text>
          ) : (
            flaggedUsers.map((user: any) => (
              <View key={user.id} style={styles.userCard}>
                <Text style={styles.userName}>{user.displayName || user.phone}</Text>
                <Text style={styles.userPhone}>{user.phone}</Text>
                <View style={styles.userBadge}>
                  <Text style={styles.userBadgeText}>{user.role}</Text>
                </View>
                {!user.verified && (
                  <View style={styles.unverifiedBadge}>
                    <Text style={styles.unverifiedText}>Unverified</Text>
                  </View>
                )}
              </View>
            ))
          )}
        </View>
      )}

      {activeSection === 'disputes' && (
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>⚠️ Dispute Management</Text>
          {disputes ? (
            <>
              <View style={styles.disputeCard}>
                <Text style={styles.disputeCount}>{disputes.openDisputes || 0}</Text>
                <Text style={styles.disputeLabel}>Open Disputes</Text>
              </View>
              <Text style={styles.disputeMessage}>{disputes.message}</Text>
            </>
          ) : (
            <Text style={styles.emptyText}>No dispute data</Text>
          )}
        </View>
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F3F4F6' },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: '#F3F4F6' },
  loadingText: { marginTop: 12, fontSize: 16, color: '#6B7280' },
  tabs: {
    flexDirection: 'row',
    backgroundColor: '#fff',
    padding: 8,
    marginHorizontal: 16,
    marginTop: 16,
    borderRadius: 12,
  },
  tab: {
    flex: 1,
    paddingVertical: 10,
    alignItems: 'center',
    borderRadius: 8,
  },
  tabActive: { backgroundColor: '#EF4444' },
  tabText: { fontSize: 14, fontWeight: '600', color: '#6B7280' },
  tabTextActive: { color: '#fff' },
  section: { padding: 16 },
  sectionTitle: { fontSize: 20, fontWeight: 'bold', color: '#1F2937', marginBottom: 16 },
  statsGrid: { flexDirection: 'row', flexWrap: 'wrap', gap: 12 },
  statCard: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    width: '47%',
    borderLeftWidth: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05,
    shadowRadius: 2,
    elevation: 2,
  },
  statValue: { fontSize: 28, fontWeight: 'bold', color: '#1F2937' },
  statTitle: { fontSize: 13, color: '#6B7280', marginTop: 4 },
  roleCard: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    marginTop: 16,
  },
  roleTitle: { fontSize: 16, fontWeight: 'bold', color: '#1F2937', marginBottom: 12 },
  roleRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: '#F3F4F6',
  },
  roleName: { fontSize: 14, color: '#374151' },
  roleCount: { fontSize: 14, fontWeight: 'bold', color: '#1F2937' },
  userCard: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    marginBottom: 8,
    flexDirection: 'row',
    alignItems: 'center',
    flexWrap: 'wrap',
  },
  userName: { fontSize: 15, fontWeight: '600', color: '#1F2937', marginRight: 8 },
  userPhone: { fontSize: 13, color: '#6B7280', flex: 1 },
  userBadge: {
    backgroundColor: '#F3F4F6',
    borderRadius: 6,
    paddingHorizontal: 8,
    paddingVertical: 2,
    marginRight: 6,
  },
  userBadgeText: { fontSize: 11, color: '#6B7280', fontWeight: '600' },
  unverifiedBadge: { backgroundColor: '#FEE2E2', borderRadius: 6, paddingHorizontal: 8, paddingVertical: 2 },
  unverifiedText: { fontSize: 11, color: '#DC2626', fontWeight: '600' },
  disputeCard: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 24,
    alignItems: 'center',
    marginBottom: 16,
  },
  disputeCount: { fontSize: 48, fontWeight: 'bold', color: '#EF4444' },
  disputeLabel: { fontSize: 14, color: '#6B7280', marginTop: 4 },
  disputeMessage: { fontSize: 14, color: '#374151', textAlign: 'center', lineHeight: 20 },
  emptyText: { fontSize: 14, color: '#9CA3AF', textAlign: 'center', marginTop: 20 },
});

