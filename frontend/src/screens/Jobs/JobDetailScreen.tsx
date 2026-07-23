import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
  TextInput,
} from 'react-native';
import api from '../../services/api';
import { useAuth } from '../../store/AuthContext';
import { Job, Bid } from '../../types';

export default function JobDetailScreen({ route, navigation }: any) {
  const { jobId } = route.params;
  const { user } = useAuth();
  const [job, setJob] = useState<Job | null>(null);
  const [bids, setBids] = useState<Bid[]>([]);
  const [loading, setLoading] = useState(true);
  const [bidAmount, setBidAmount] = useState('');
  const [bidMessage, setBidMessage] = useState('');
  const [placingBid, setPlacingBid] = useState(false);

  useEffect(() => {
    loadJobDetails();
  }, [jobId]);

  const loadJobDetails = async () => {
    try {
      const jobResponse = await api.getJobById(jobId);
      if (jobResponse.success) setJob(jobResponse.data);

      const bidsResponse = await api.getBidsForJob(jobId);
      if (bidsResponse.success) setBids(bidsResponse.data || []);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handlePlaceBid = async () => {
    if (!bidAmount) {
      Alert.alert('Error', 'Please enter a bid amount');
      return;
    }
    setPlacingBid(true);
    try {
      const response = await api.placeBid(jobId, parseFloat(bidAmount), bidMessage);
      if (response.success) {
        Alert.alert('Success', 'Bid placed!');
        setBidAmount('');
        setBidMessage('');
        loadJobDetails();
      }
    } catch (err: any) {
      Alert.alert('Error', err.message || 'Failed to place bid');
    } finally {
      setPlacingBid(false);
    }
  };

  const handleAcceptBid = async (bidId: string) => {
    try {
      const response = await api.acceptBid(bidId);
      if (response.success) {
        Alert.alert('Bid Accepted', 'Contract created. Escrow payment initiated.');
        loadJobDetails();
      }
    } catch (err: any) {
      Alert.alert('Error', err.message || 'Failed to accept bid');
    }
  };

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color="#F59E0B" />
      </View>
    );
  }

  if (!job) {
    return (
      <View style={styles.center}>
        <Text>Job not found</Text>
      </View>
    );
  }

  const isMiner = user?.role === 'MINER' && user.id === job.minerId;
  const isHauler = user?.role === 'HAULER';

  return (
    <ScrollView style={styles.container}>
      {/* Job Details */}
      <View style={styles.card}>
        <Text style={styles.cargoType}>{job.cargoType}</Text>
        <Text style={styles.price}>GH₵ {job.offeredPrice.toLocaleString()}</Text>
        <View style={styles.row}>
          <Text style={styles.label}>Status: </Text>
          <Text style={[styles.status, { color: job.status === 'OPEN' ? '#10B981' : '#F59E0B' }]}>
            {job.status}
          </Text>
        </View>
        <View style={styles.divider} />
        <View style={styles.locationRow}>
          <Text style={styles.locationLabel}>📍 Pickup:</Text>
          <Text style={styles.locationText}>{job.pickupAddress}</Text>
        </View>
        {job.dropoffAddress && (
          <View style={styles.locationRow}>
            <Text style={styles.locationLabel}>🏁 Dropoff:</Text>
            <Text style={styles.locationText}>{job.dropoffAddress}</Text>
          </View>
        )}
        {job.cargoDescription && (
          <View style={styles.descBox}>
            <Text style={styles.descText}>{job.cargoDescription}</Text>
          </View>
        )}
        {job.weight && <Text style={styles.detail}>Weight: {job.weight}kg</Text>}
        <Text style={styles.detail}>Bids: {job.bidCount}</Text>
      </View>

      {/* Bids Section */}
      <Text style={styles.sectionTitle}>Bids ({bids.length})</Text>
      {bids.map((bid) => (
        <View key={bid.id} style={styles.bidCard}>
          <View style={styles.bidHeader}>
            <Text style={styles.bidAmount}>GH₵ {bid.amountGhes.toLocaleString()}</Text>
            <Text style={[styles.bidStatus, { 
              color: bid.status === 'ACCEPTED' ? '#10B981' : '#F59E0B' 
            }]}>{bid.status}</Text>
          </View>
          {bid.message && <Text style={styles.bidMessage}>"{bid.message}"</Text>}
          <Text style={styles.bidTime}>{new Date(bid.createdAt).toLocaleDateString()}</Text>
          {isMiner && bid.status === 'PENDING' && (
            <TouchableOpacity
              style={styles.acceptButton}
              onPress={() => handleAcceptBid(bid.id)}
            >
              <Text style={styles.acceptButtonText}>Accept Bid</Text>
            </TouchableOpacity>
          )}
        </View>
      ))}

      {/* Place Bid (Hauler) */}
      {isHauler && job.status === 'OPEN' && (
        <View style={styles.card}>
          <Text style={styles.sectionTitle}>Place Your Bid</Text>
          <TextInput
            style={styles.input}
            placeholder="Your bid amount (GH₵)"
            placeholderTextColor="#9CA3AF"
            value={bidAmount}
            onChangeText={setBidAmount}
            keyboardType="numeric"
          />
          <TextInput
            style={[styles.input, styles.textArea]}
            placeholder="Message to miner (optional)"
            placeholderTextColor="#9CA3AF"
            value={bidMessage}
            onChangeText={setBidMessage}
            multiline
          />
          <TouchableOpacity
            style={[styles.bidButton, placingBid && { opacity: 0.7 }]}
            onPress={handlePlaceBid}
            disabled={placingBid}
          >
            {placingBid ? (
              <ActivityIndicator color="#fff" />
            ) : (
              <Text style={styles.bidButtonText}>Submit Bid</Text>
            )}
          </TouchableOpacity>
        </View>
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F3F4F6' },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center' },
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
  cargoType: { fontSize: 24, fontWeight: 'bold', color: '#1F2937' },
  price: { fontSize: 32, fontWeight: 'bold', color: '#059669', marginVertical: 8 },
  row: { flexDirection: 'row', alignItems: 'center', marginBottom: 8 },
  label: { fontSize: 14, color: '#6B7280' },
  status: { fontSize: 14, fontWeight: '600' },
  divider: { height: 1, backgroundColor: '#E5E7EB', marginVertical: 12 },
  locationRow: { flexDirection: 'row', marginBottom: 6 },
  locationLabel: { fontSize: 14, color: '#6B7280', marginRight: 4 },
  locationText: { fontSize: 14, color: '#374151', flex: 1 },
  descBox: { backgroundColor: '#F9FAFB', borderRadius: 8, padding: 12, marginVertical: 8 },
  descText: { fontSize: 14, color: '#4B5563', lineHeight: 20 },
  detail: { fontSize: 14, color: '#6B7280', marginBottom: 4 },
  sectionTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#1F2937',
    marginHorizontal: 16,
    marginTop: 16,
    marginBottom: 8,
  },
  bidCard: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 16,
    marginHorizontal: 16,
    marginBottom: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05,
    shadowRadius: 2,
    elevation: 2,
  },
  bidHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: 4 },
  bidAmount: { fontSize: 18, fontWeight: 'bold', color: '#1F2937' },
  bidStatus: { fontSize: 13, fontWeight: '600' },
  bidMessage: { fontSize: 14, color: '#6B7280', fontStyle: 'italic', marginVertical: 4 },
  bidTime: { fontSize: 12, color: '#9CA3AF' },
  acceptButton: {
    backgroundColor: '#059669',
    borderRadius: 8,
    padding: 10,
    alignItems: 'center',
    marginTop: 8,
  },
  acceptButtonText: { color: '#fff', fontWeight: 'bold' },
  input: {
    borderWidth: 1,
    borderColor: '#D1D5DB',
    borderRadius: 12,
    padding: 14,
    fontSize: 15,
    color: '#1F2937',
    backgroundColor: '#F9FAFB',
    marginBottom: 12,
  },
  textArea: { minHeight: 80, textAlignVertical: 'top' },
  bidButton: { backgroundColor: '#F59E0B', borderRadius: 12, padding: 14, alignItems: 'center' },
  bidButtonText: { color: '#fff', fontSize: 16, fontWeight: 'bold' },
});

