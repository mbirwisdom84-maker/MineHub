import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
  FlatList,
} from 'react-native';
import * as Location from 'expo-location';
import api from '../../services/api';

export default function TripTrackingScreen({ route, navigation }: any) {
  const contractId = route?.params?.contractId;
  const [tracking, setTracking] = useState(false);
  const [locations, setLocations] = useState<any[]>([]);
  const [shareLink, setShareLink] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const startTracking = async () => {
    const { status } = await Location.requestForegroundPermissionsAsync();
    if (status !== 'granted') {
      Alert.alert('Permission Denied', 'Location permission is needed for tracking.');
      return;
    }
    setTracking(true);
  };

  const sendLocationUpdate = async () => {
    if (!contractId || !tracking) return;
    try {
      const loc = await Location.getCurrentPositionAsync({});
      await api.sendLocationUpdate(contractId, loc.coords.latitude, loc.coords.longitude);
      setLocations(prev => [...prev, {
        lat: loc.coords.latitude,
        lng: loc.coords.longitude,
        time: new Date().toLocaleTimeString(),
      }]);
    } catch (err) {
      console.error('Failed to send location', err);
    }
  };

  // Send location every 30 seconds when tracking
  useEffect(() => {
    if (!tracking) return;
    const interval = setInterval(sendLocationUpdate, 30000);
    return () => clearInterval(interval);
  }, [tracking]);

  const generateShareLink = async () => {
    if (!contractId) return;
    setLoading(true);
    try {
      const response = await api.getShareLink(contractId);
      if (response.success && response.data) {
        setShareLink(response.data.shareUrl || response.data.shareId);
      }
    } catch (err) {
      Alert.alert('Error', 'Failed to generate share link');
    } finally {
      setLoading(false);
    }
  };

  return (
    <View style={styles.container}>
      <View style={styles.mapPlaceholder}>
        <Text style={styles.mapIcon}>🗺️</Text>
        <Text style={styles.mapTitle}>Live Trip Tracking</Text>
        <Text style={styles.mapSubtitle}>
          {tracking ? 'Tracking active - sending updates every 30s' : 'Start tracking to share your trip'}
        </Text>
      </View>

      {!tracking ? (
        <TouchableOpacity style={styles.startButton} onPress={startTracking}>
          <Text style={styles.startButtonText}>▶ Start Tracking</Text>
        </TouchableOpacity>
      ) : (
        <TouchableOpacity style={styles.stopButton} onPress={() => setTracking(false)}>
          <Text style={styles.stopButtonText}>⏹ Stop Tracking</Text>
        </TouchableOpacity>
      )}

      <TouchableOpacity
        style={styles.shareButton}
        onPress={generateShareLink}
        disabled={loading}
      >
        <Text style={styles.shareButtonText}>
          {loading ? 'Generating...' : '🔗 Generate Share Link'}
        </Text>
      </TouchableOpacity>

      {shareLink && (
        <View style={styles.shareLinkBox}>
          <Text style={styles.shareLinkLabel}>Share this link:</Text>
          <Text style={styles.shareLinkText}>{shareLink}</Text>
        </View>
      )}

      <Text style={styles.sectionTitle}>Location Updates</Text>
      <FlatList
        data={locations}
        keyExtractor={(_, idx) => idx.toString()}
        renderItem={({ item }) => (
          <View style={styles.locationItem}>
            <Text style={styles.locationCoords}>
              📍 {item.lat.toFixed(4)}, {item.lng.toFixed(4)}
            </Text>
            <Text style={styles.locationTime}>{item.time}</Text>
          </View>
        )}
        ListEmptyComponent={
          <Text style={styles.emptyText}>
            {tracking ? 'Waiting for location updates...' : 'No location data yet'}
          </Text>
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F3F4F6' },
  mapPlaceholder: {
    backgroundColor: '#1F2937',
    padding: 40,
    alignItems: 'center',
    margin: 16,
    borderRadius: 16,
  },
  mapIcon: { fontSize: 48, marginBottom: 12 },
  mapTitle: { fontSize: 20, fontWeight: 'bold', color: '#fff', marginBottom: 8 },
  mapSubtitle: { fontSize: 14, color: '#9CA3AF', textAlign: 'center' },
  startButton: {
    backgroundColor: '#10B981',
    borderRadius: 12,
    padding: 16,
    marginHorizontal: 16,
    alignItems: 'center',
  },
  startButtonText: { color: '#fff', fontSize: 18, fontWeight: 'bold' },
  stopButton: {
    backgroundColor: '#EF4444',
    borderRadius: 12,
    padding: 16,
    marginHorizontal: 16,
    alignItems: 'center',
  },
  stopButtonText: { color: '#fff', fontSize: 18, fontWeight: 'bold' },
  shareButton: {
    backgroundColor: '#3B82F6',
    borderRadius: 12,
    padding: 14,
    margin: 16,
    alignItems: 'center',
  },
  shareButtonText: { color: '#fff', fontSize: 16, fontWeight: '600' },
  shareLinkBox: {
    backgroundColor: '#EFF6FF',
    borderRadius: 8,
    padding: 12,
    marginHorizontal: 16,
    marginBottom: 16,
  },
  shareLinkLabel: { fontSize: 12, color: '#6B7280', marginBottom: 4 },
  shareLinkText: { fontSize: 14, color: '#3B82F6', fontWeight: '600' },
  sectionTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#1F2937',
    marginHorizontal: 16,
    marginBottom: 8,
  },
  locationItem: {
    backgroundColor: '#fff',
    borderRadius: 8,
    padding: 12,
    marginHorizontal: 16,
    marginBottom: 4,
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  locationCoords: { fontSize: 13, color: '#374151' },
  locationTime: { fontSize: 12, color: '#9CA3AF' },
  emptyText: { textAlign: 'center', color: '#9CA3AF', marginTop: 20 },
});

