import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
} from 'react-native';
import api from '../../services/api';
import { Equipment } from '../../types';

export default function EquipmentDetailScreen({ route, navigation }: any) {
  const { equipmentId } = route.params;
  const [equipment, setEquipment] = useState<Equipment | null>(null);
  const [loading, setLoading] = useState(true);
  const [booking, setBooking] = useState(false);

  useEffect(() => {
    loadEquipmentDetails();
  }, [equipmentId]);

  const loadEquipmentDetails = async () => {
    try {
      // In production, fetch from /equipment/{id}
      const response = await api.getAvailableEquipment();
      if (response.success && response.data) {
        const found = response.data.find((e: Equipment) => e.id === equipmentId);
        setEquipment(found || null);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleBook = async () => {
    if (!equipment) return;
    setBooking(true);
    try {
      const startDate = new Date().toISOString();
      const endDate = new Date(Date.now() + 7 * 86400000).toISOString();
      const response = await api.bookEquipment(equipmentId, startDate, endDate);
      if (response.success) {
        Alert.alert(
          'Booking Successful',
          `You've rented ${equipment.name} for 7 days. Payment held in escrow.`,
          [{ text: 'OK', onPress: () => navigation.goBack() }]
        );
      }
    } catch (err: any) {
      Alert.alert('Error', err.message || 'Failed to book equipment');
    } finally {
      setBooking(false);
    }
  };

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color="#8B5CF6" />
      </View>
    );
  }

  if (!equipment) {
    return (
      <View style={styles.center}>
        <Text style={styles.errorText}>Equipment not found</Text>
      </View>
    );
  }

  return (
    <ScrollView style={styles.container}>
      <View style={styles.imagePlaceholder}>
        <Text style={styles.imageIcon}>🔧</Text>
        <Text style={styles.imageText}>{equipment.name}</Text>
      </View>

      <View style={styles.card}>
        <Text style={styles.name}>{equipment.name}</Text>
        <View style={styles.statusRow}>
          <View style={[styles.statusDot, { backgroundColor: equipment.available ? '#10B981' : '#EF4444' }]} />
          <Text style={styles.statusText}>{equipment.available ? 'Available' : 'Rented'}</Text>
        </View>

        <Text style={styles.price}>GH₵ {equipment.dailyRate.toLocaleString()} / day</Text>

        <View style={styles.divider} />

        <Text style={styles.sectionTitle}>Description</Text>
        <Text style={styles.description}>{equipment.description || 'No description provided'}</Text>

        <View style={styles.detailRow}>
          <Text style={styles.detailLabel}>Category</Text>
          <Text style={styles.detailValue}>{equipment.category}</Text>
        </View>

        <View style={styles.detailRow}>
          <Text style={styles.detailLabel}>Location</Text>
          <Text style={styles.detailValue}>{equipment.location}</Text>
        </View>

        <View style={styles.detailRow}>
          <Text style={styles.detailLabel}>Owner</Text>
          <Text style={styles.detailValue}>{equipment.ownerName}</Text>
        </View>
      </View>

      <TouchableOpacity
        style={[styles.bookButton, (!equipment.available || booking) && styles.bookButtonDisabled]}
        onPress={handleBook}
        disabled={!equipment.available || booking}
      >
        {booking ? (
          <ActivityIndicator color="#fff" />
        ) : (
          <Text style={styles.bookButtonText}>
            {equipment.available ? 'Book Now (Escrow Protected)' : 'Currently Unavailable'}
          </Text>
        )}
      </TouchableOpacity>

      <View style={styles.escrowInfo}>
        <Text style={styles.escrowTitle}>🔒 Escrow Protection</Text>
        <Text style={styles.escrowText}>
          Your payment is held securely until the equipment is delivered and inspected. 
          Funds are only released when you confirm satisfaction.
        </Text>
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F3F4F6' },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center' },
  errorText: { fontSize: 16, color: '#EF4444' },
  imagePlaceholder: {
    backgroundColor: '#EDE9FE',
    padding: 40,
    alignItems: 'center',
  },
  imageIcon: { fontSize: 64, marginBottom: 8 },
  imageText: { fontSize: 16, color: '#6D28D9', fontWeight: '600' },
  card: {
    backgroundColor: '#fff',
    borderRadius: 16,
    padding: 20,
    margin: 16,
    marginBottom: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  name: { fontSize: 24, fontWeight: 'bold', color: '#1F2937', marginBottom: 8 },
  statusRow: { flexDirection: 'row', alignItems: 'center', marginBottom: 12 },
  statusDot: { width: 10, height: 10, borderRadius: 5, marginRight: 6 },
  statusText: { fontSize: 14, color: '#6B7280', fontWeight: '500' },
  price: { fontSize: 28, fontWeight: 'bold', color: '#7C3AED' },
  divider: { height: 1, backgroundColor: '#E5E7EB', marginVertical: 16 },
  sectionTitle: { fontSize: 16, fontWeight: 'bold', color: '#1F2937', marginBottom: 8 },
  description: { fontSize: 15, color: '#6B7280', lineHeight: 22, marginBottom: 16 },
  detailRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: '#F3F4F6',
  },
  detailLabel: { fontSize: 14, color: '#6B7280' },
  detailValue: { fontSize: 14, color: '#1F2937', fontWeight: '600' },
  bookButton: {
    backgroundColor: '#8B5CF6',
    borderRadius: 12,
    padding: 16,
    marginHorizontal: 16,
    alignItems: 'center',
  },
  bookButtonDisabled: { opacity: 0.5 },
  bookButtonText: { color: '#fff', fontSize: 16, fontWeight: 'bold' },
  escrowInfo: {
    backgroundColor: '#FEF3C7',
    borderRadius: 12,
    padding: 16,
    margin: 16,
  },
  escrowTitle: { fontSize: 14, fontWeight: 'bold', color: '#92400E', marginBottom: 4 },
  escrowText: { fontSize: 13, color: '#92400E', lineHeight: 18 },
});

