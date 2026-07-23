import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ActivityIndicator,
  FlatList,
} from 'react-native';
import api from '../../services/api';

export default function TripWatchScreen({ route }: any) {
  const { shareId } = route.params;
  const [locations, setLocations] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadSharedTrip();
  }, [shareId]);

  const loadSharedTrip = async () => {
    try {
      const response = await api.getTripByShareLink(shareId);
      if (response.success && response.data) {
        setLocations(response.data.locations || []);
      } else {
        setError('Trip not found');
      }
    } catch (err) {
      setError('Failed to load trip data');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" color="#3B82F6" />
        <Text style={styles.loadingText}>Loading trip...</Text>
      </View>
    );
  }

  if (error) {
    return (
      <View style={styles.center}>
        <Text style={styles.errorIcon}>🔗</Text>
        <Text style={styles.errorText}>{error}</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <View style={styles.mapPlaceholder}>
        <Text style={styles.mapIcon}>🗺️</Text>
        <Text style={styles.mapTitle}>Trip Watch</Text>
        <Text style={styles.mapSubtitle}>Real-time location sharing</Text>
      </View>

      <Text style={styles.sectionTitle}>Location History ({locations.length})</Text>
      <FlatList
        data={locations}
        keyExtractor={(_, idx) => idx.toString()}
        renderItem={({ item, index }) => (
          <View style={styles.locationItem}>
            <Text style={styles.locationIndex}>#{index + 1}</Text>
            <View style={styles.locationDetails}>
              <Text style={styles.locationCoords}>
                {item.lat?.toFixed(4)}, {item.lng?.toFixed(4)}
              </Text>
              <Text style={styles.locationTime}>
                {item.timestamp ? new Date(item.timestamp).toLocaleString() : 'N/A'}
              </Text>
            </View>
          </View>
        )}
        ListEmptyComponent={
          <Text style={styles.emptyText}>No location data available yet</Text>
        }
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F3F4F6' },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: '#F3F4F6' },
  loadingText: { marginTop: 12, fontSize: 16, color: '#6B7280' },
  errorIcon: { fontSize: 48, marginBottom: 12 },
  errorText: { fontSize: 16, color: '#EF4444', textAlign: 'center' },
  mapPlaceholder: {
    backgroundColor: '#1E3A5F',
    padding: 40,
    alignItems: 'center',
    margin: 16,
    borderRadius: 16,
  },
  mapIcon: { fontSize: 48, marginBottom: 12 },
  mapTitle: { fontSize: 20, fontWeight: 'bold', color: '#fff', marginBottom: 8 },
  mapSubtitle: { fontSize: 14, color: '#93C5FD', textAlign: 'center' },
  sectionTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#1F2937',
    marginHorizontal: 16,
    marginBottom: 8,
  },
  locationItem: {
    flexDirection: 'row',
    backgroundColor: '#fff',
    borderRadius: 8,
    padding: 12,
    marginHorizontal: 16,
    marginBottom: 4,
    alignItems: 'center',
  },
  locationIndex: {
    fontSize: 14,
    fontWeight: 'bold',
    color: '#3B82F6',
    marginRight: 12,
    width: 30,
  },
  locationDetails: { flex: 1 },
  locationCoords: { fontSize: 13, color: '#374151', fontFamily: 'monospace' },
  locationTime: { fontSize: 11, color: '#9CA3AF', marginTop: 2 },
  emptyText: { textAlign: 'center', color: '#9CA3AF', marginTop: 20 },
});

