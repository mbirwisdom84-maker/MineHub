import React, { useState, useRef } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  FlatList,
  TextInput,
  Alert,
  ActivityIndicator,
} from 'react-native';
import { Audio } from 'expo-av';
import * as FileSystem from 'expo-file-system';
import { useAuth } from '../../store/AuthContext';
import api from '../../services/api';

const LANGUAGES = [
  { code: 'EN', name: 'English' },
  { code: 'TW', name: 'Twi' },
  { code: 'HA', name: 'Hausa' },
  { code: 'PI', name: 'Pidgin' },
];

export default function ChatScreen({ route }: any) {
  const receiverId = route?.params?.userId;
  const receiverName = route?.params?.userName || 'Support';
  const { user } = useAuth();
  const [messages, setMessages] = useState<any[]>([]);
  const [recording, setRecording] = useState<Audio.Recording | null>(null);
  const [isRecording, setIsRecording] = useState(false);
  const [language, setLanguage] = useState('EN');
  const [transcript, setTranscript] = useState('');
  const [showLanguages, setShowLanguages] = useState(false);

  const startRecording = async () => {
    try {
      const { granted } = await Audio.requestPermissionsAsync();
      if (!granted) {
        Alert.alert('Permission Denied', 'Microphone permission is needed.');
        return;
      }

      await Audio.setAudioModeAsync({
        allowsRecordingIOS: true,
        playsInSilentModeIOS: true,
      });

      const { recording: newRecording } = await Audio.Recording.createAsync(
        Audio.RecordingOptionsPresets.HIGH_QUALITY
      );
      setRecording(newRecording);
      setIsRecording(true);
    } catch (err) {
      Alert.alert('Error', 'Failed to start recording');
    }
  };

  const stopRecording = async () => {
    if (!recording) return;
    setIsRecording(false);
    try {
      await recording.stopAndUnloadAsync();
      const uri = recording.getURI();
      setRecording(null);

      if (uri && receiverId) {
        const response = await api.sendVoiceNote(receiverId, uri, language);
        if (response.success) {
          setTranscript(response.data?.transcript || 'Transcription available');
          setMessages(prev => [...prev, {
            id: Date.now().toString(),
            text: '🎤 Voice note sent',
            transcript: response.data?.transcript,
            createdAt: new Date().toISOString(),
            isMine: true,
          }]);
        }
      }
    } catch (err) {
      Alert.alert('Error', 'Failed to send voice note');
    }
  };

  const renderMessage = ({ item }: { item: any }) => (
    <View style={[styles.messageBubble, item.isMine ? styles.myMessage : styles.theirMessage]}>
      {item.text && <Text style={styles.messageText}>{item.text}</Text>}
      {item.transcript && (
        <View style={styles.transcriptBox}>
          <Text style={styles.transcriptLabel}>📝 Transcript:</Text>
          <Text style={styles.transcriptText}>{item.transcript}</Text>
        </View>
      )}
      <Text style={styles.messageTime}>
        {new Date(item.createdAt).toLocaleTimeString()}
      </Text>
    </View>
  );

  return (
    <View style={styles.container}>
      {/* Language Selector */}
      <View style={styles.languageBar}>
        <TouchableOpacity
          style={styles.languageSelector}
          onPress={() => setShowLanguages(!showLanguages)}
        >
          <Text style={styles.languageText}>
            🗣️ {LANGUAGES.find(l => l.code === language)?.name || 'English'}
          </Text>
        </TouchableOpacity>
        {showLanguages && (
          <View style={styles.languageDropdown}>
            {LANGUAGES.map(lang => (
              <TouchableOpacity
                key={lang.code}
                style={[styles.languageOption, language === lang.code && styles.languageOptionActive]}
                onPress={() => {
                  setLanguage(lang.code);
                  setShowLanguages(false);
                }}
              >
                <Text style={styles.languageOptionText}>{lang.name}</Text>
              </TouchableOpacity>
            ))}
          </View>
        )}
      </View>

      {/* Messages */}
      <FlatList
        data={messages}
        renderItem={renderMessage}
        keyExtractor={item => item.id}
        style={styles.messageList}
        contentContainerStyle={styles.messageContent}
        ListEmptyComponent={
          <View style={styles.empty}>
            <Text style={styles.emptyIcon}>💬</Text>
            <Text style={styles.emptyText}>
              Send a voice note to start chatting{'\n'}with {receiverName}
            </Text>
          </View>
        }
      />

      {/* Voice Recorder */}
      <View style={styles.recorderBar}>
        {transcript ? (
          <View style={styles.transcriptPreview}>
            <Text style={styles.transcriptPreviewText} numberOfLines={2}>{transcript}</Text>
          </View>
        ) : null}
        <TouchableOpacity
          style={[styles.recordButton, isRecording && styles.recordingActive]}
          onPress={isRecording ? stopRecording : startRecording}
        >
          <Text style={styles.recordButtonText}>
            {isRecording ? '⏹ Stop Recording' : '🎤 Hold to Record'}
          </Text>
        </TouchableOpacity>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F3F4F6' },
  languageBar: {
    backgroundColor: '#fff',
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: '#E5E7EB',
    zIndex: 10,
  },
  languageSelector: {
    backgroundColor: '#F3F4F6',
    borderRadius: 8,
    padding: 10,
    alignSelf: 'flex-start',
  },
  languageText: { fontSize: 14, fontWeight: '600', color: '#374151' },
  languageDropdown: {
    position: 'absolute',
    top: 50,
    left: 16,
    backgroundColor: '#fff',
    borderRadius: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.15,
    shadowRadius: 8,
    elevation: 8,
    zIndex: 20,
  },
  languageOption: {
    paddingHorizontal: 20,
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#F3F4F6',
  },
  languageOptionActive: { backgroundColor: '#FEF3C7' },
  languageOptionText: { fontSize: 14, color: '#374151', fontWeight: '500' },
  messageList: { flex: 1 },
  messageContent: { padding: 16 },
  messageBubble: {
    maxWidth: '80%',
    borderRadius: 16,
    padding: 12,
    marginBottom: 8,
  },
  myMessage: {
    backgroundColor: '#F59E0B',
    alignSelf: 'flex-end',
    borderBottomRightRadius: 4,
  },
  theirMessage: {
    backgroundColor: '#fff',
    alignSelf: 'flex-start',
    borderBottomLeftRadius: 4,
  },
  messageText: { fontSize: 15, color: '#1F2937' },
  transcriptBox: {
    backgroundColor: 'rgba(255,255,255,0.2)',
    borderRadius: 8,
    padding: 8,
    marginTop: 8,
  },
  transcriptLabel: { fontSize: 11, color: '#6B7280', marginBottom: 2 },
  transcriptText: { fontSize: 13, color: '#374151', fontStyle: 'italic' },
  messageTime: { fontSize: 11, color: '#9CA3AF', marginTop: 4, alignSelf: 'flex-end' },
  empty: { alignItems: 'center', paddingTop: 100 },
  emptyIcon: { fontSize: 48, marginBottom: 12 },
  emptyText: { fontSize: 15, color: '#9CA3AF', textAlign: 'center', lineHeight: 22 },
  recorderBar: {
    backgroundColor: '#fff',
    padding: 16,
    borderTopWidth: 1,
    borderTopColor: '#E5E7EB',
  },
  transcriptPreview: {
    backgroundColor: '#FEF3C7',
    borderRadius: 8,
    padding: 10,
    marginBottom: 8,
  },
  transcriptPreviewText: { fontSize: 12, color: '#92400E' },
  recordButton: {
    backgroundColor: '#F59E0B',
    borderRadius: 12,
    padding: 14,
    alignItems: 'center',
  },
  recordingActive: { backgroundColor: '#EF4444' },
  recordButtonText: { color: '#fff', fontSize: 16, fontWeight: 'bold' },
});

