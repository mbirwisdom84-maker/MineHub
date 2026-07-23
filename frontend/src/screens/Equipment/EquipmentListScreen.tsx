import React, { useState, useEffect, useCallback } from 'react';
import {
  View,
  Text,
  FlatList,
  TouchableOpacity,
  StyleSheet,
  RefreshControl,
  ActivityIndicator,
} from 'react-native';
import api from '../../services/api';
import { Equipment } from '../../types';

export default function EquipmentListScreen({ navigation }: any) {
  const [equipment, setEquipment] = useState<Equipment[]>([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  const loadEquipment = useCallback(async () => {
    try {
      const response = await api.getAvailableEquipment();
      if (response.success && response.data) {
        setEquipment(response.data);
      }
    } catch (err) {
      console.error('Failed to load equipment', err);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useEffect(() => {
    loadEquipment();
  }, [loadEquipment]);

  const onRefresh = () => {
    setRefreshing(true);
    loadEquipment();
  };

  const renderEquipment = ({ item }: { item: Equipment }) => (
    <TouchableOpacity
      style={styles.card}
      onPress={() => navigation.navigate('EquipmentDetail', { equipmentId: item.id })}
    >
      <View style={styles.cardHeader}>
        <Text style={styles.equipmentName}>{item.name}</Text>
        <View style={[styles.statusDot, { backgroundColor: item.available ? '#10B981' : '#EF4444' }]} />
      </View>
      <Text style={styles.category}>{item.category}</Text>
      <Text style={styles.dailyRate}>GH₵ {item.dailyRate.toLocaleString()} / day</Text>
      <View style={styles.cardFooter}>
        <Text style={styles.locationText}>📍 {item.location}</Text>
        <Text style={styles.ownerText}>by {item.ownerName}</Text>
      </View>
    </TouchableOpacity>
  );

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color="#8B5CF6" />
        <Text style={styles.loadingText}>Loading equipment...</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <FlatList
        data={equipment}
        renderItem={renderEquipment}
        keyExtractor={(item) => item.id}
        contentContainerStyle={styles.list}
        refreshControl={
          <RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor="#8B5CF6" />
        }
        ListEmptyComponent={
          <View style={styles.empty}>
            <Text style={styles.emptyIcon}>🔧</Text>
            <Text style={styles.emptyTitle}>No equipment available</Text>
            <Text style={styles.emptyText}>Check back later for new listings</Text>
          </View>
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F3F4F6' },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: '#F3F4F6' },
  loadingText: { marginTop: 12, fontSize: 16, color: '#6B7280' },
  list: { padding: 16 },
  card: {
    backgroundColor: '#fff',
    borderRadius: 16,
    padding: 16,
    marginBottom: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  cardHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 4,
  },
  equipmentName: { fontSize: 18, fontWeight: 'bold', color: '#1F2937' },
  statusDot: { width: 12, height: 12, borderRadius: 6 },
  category: { fontSize: 13, color: '#6B7280', marginBottom: 8 },
  dailyRate: { fontSize: 22, fontWeight: 'bold', color: '#7C3AED', marginBottom: 12 },
  cardFooter: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingTop: 12,
    borderTopWidth: 1,
    borderTopColor: '#F3F4F6',
  },
  locationText: { fontSize: 13, color: '#374151' },
  ownerText: { fontSize: 13, color: '#9CA3AF' },
  empty: { alignItems: 'center', paddingTop: 80 },
  emptyIcon: { fontSize: 60, marginBottom: 16 },
  emptyTitle: { fontSize: 20, fontWeight: 'bold', color: '#1F2937', marginBottom: 8 },
  emptyText: { fontSize: 14, color: '#9CA3AF' },
});

