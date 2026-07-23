import React from 'react';
import { ActivityIndicator, View } from 'react-native';
import { NavigationContainer } from '@react-navigation/native';
import { createStackNavigator } from '@react-navigation/stack';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { useAuth } from '../store/AuthContext';

// Screens
import LoginScreen from '../screens/Auth/LoginScreen';
import RegisterScreen from '../screens/Auth/RegisterScreen';
import JobListScreen from '../screens/Jobs/JobListScreen';
import PostJobScreen from '../screens/Jobs/PostJobScreen';
import JobDetailScreen from '../screens/Jobs/JobDetailScreen';
import TripTrackingScreen from '../screens/Tracking/TripTrackingScreen';
import TripWatchScreen from '../screens/Tracking/TripWatchScreen';
import ChatScreen from '../screens/Chat/ChatScreen';
import EquipmentListScreen from '../screens/Equipment/EquipmentListScreen';
import EquipmentDetailScreen from '../screens/Equipment/EquipmentDetailScreen';
import AdminDashboardScreen from '../screens/Admin/AdminDashboardScreen';

export type RootStackParamList = {
  Login: undefined;
  Register: undefined;
  Main: undefined;
  JobDetail: { jobId: string };
  TripTracking: { contractId: string };
  TripWatch: { shareId: string };
  Chat: { userId: string; userName: string };
  EquipmentDetail: { equipmentId: string };
  AdminDashboard: undefined;
};

const RootStack = createStackNavigator<RootStackParamList>();
const AuthStack = createStackNavigator<RootStackParamList>();
const MinerTab = createBottomTabNavigator();
const HaulerTab = createBottomTabNavigator();
const EquipmentOwnerTab = createBottomTabNavigator();
const AdminTab = createBottomTabNavigator();

function AuthNavigator() {
  return (
    <AuthStack.Navigator screenOptions={{ headerShown: false }}>
      <AuthStack.Screen name="Login" component={LoginScreen} />
      <AuthStack.Screen name="Register" component={RegisterScreen} />
    </AuthStack.Navigator>
  );
}

function MinerTabs() {
  return (
    <MinerTab.Navigator
      screenOptions={{
        headerStyle: { backgroundColor: '#F59E0B' },
        headerTintColor: '#fff',
        tabBarActiveTintColor: '#F59E0B',
      }}
    >
      <MinerTab.Screen name="Jobs" component={JobListScreen} options={{ title: 'Find Haulers' }} />
      <MinerTab.Screen name="PostJob" component={PostJobScreen} options={{ title: 'Post a Job' }} />
      <MinerTab.Screen name="Chat" component={ChatScreen} options={{ title: 'Messages' }} />
    </MinerTab.Navigator>
  );
}

function HaulerTabs() {
  return (
    <HaulerTab.Navigator
      screenOptions={{
        headerStyle: { backgroundColor: '#10B981' },
        headerTintColor: '#fff',
        tabBarActiveTintColor: '#10B981',
      }}
    >
      <HaulerTab.Screen name="Jobs" component={JobListScreen} options={{ title: 'Browse Jobs' }} />
      <HaulerTab.Screen name="Tracking" component={TripTrackingScreen} options={{ title: 'My Trips' }} />
      <HaulerTab.Screen name="Chat" component={ChatScreen} options={{ title: 'Messages' }} />
    </HaulerTab.Navigator>
  );
}

function EquipmentOwnerTabs() {
  return (
    <EquipmentOwnerTab.Navigator
      screenOptions={{
        headerStyle: { backgroundColor: '#8B5CF6' },
        headerTintColor: '#fff',
        tabBarActiveTintColor: '#8B5CF6',
      }}
    >
      <EquipmentOwnerTab.Screen name="Equipment" component={EquipmentListScreen} options={{ title: 'My Equipment' }} />
      <EquipmentOwnerTab.Screen name="AddEquipment" component={PostJobScreen} options={{ title: 'Add Equipment' }} />
      <EquipmentOwnerTab.Screen name="Chat" component={ChatScreen} options={{ title: 'Messages' }} />
    </EquipmentOwnerTab.Navigator>
  );
}

function AdminTabs() {
  return (
    <AdminTab.Navigator
      screenOptions={{
        headerStyle: { backgroundColor: '#EF4444' },
        headerTintColor: '#fff',
        tabBarActiveTintColor: '#EF4444',
      }}
    >
      <AdminTab.Screen name="Dashboard" component={AdminDashboardScreen} options={{ title: 'Admin Panel' }} />
      <AdminTab.Screen name="Jobs" component={JobListScreen} options={{ title: 'All Jobs' }} />
    </AdminTab.Navigator>
  );
}

/** Returns the root-level tab component for the logged-in user's role */
function MainScreen() {
  const { user } = useAuth();

  if (user?.role === 'HAULER') {
    return <HaulerTabs />;
  }
  if (user?.role === 'EQUIPMENT_OWNER') {
    return <EquipmentOwnerTabs />;
  }
  if (user?.role === 'ADMIN') {
    return <AdminTabs />;
  }
  // Default: MINER
  return <MinerTabs />;
}

export default function AppNavigator() {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center', backgroundColor: '#F59E0B' }}>
        <ActivityIndicator size="large" color="#fff" />
      </View>
    );
  }

  return (
    <NavigationContainer>
      <RootStack.Navigator>
        {isAuthenticated ? (
          <>
            <RootStack.Screen
              name="Main"
              component={MainScreen}
              options={{ headerShown: false }}
            />
            <RootStack.Screen
              name="JobDetail"
              component={JobDetailScreen}
              options={{ title: 'Job Details' }}
            />
            <RootStack.Screen
              name="TripTracking"
              component={TripTrackingScreen}
              options={{ title: 'Live Tracking' }}
            />
            <RootStack.Screen
              name="TripWatch"
              component={TripWatchScreen}
              options={{ title: 'Trip View' }}
            />
            <RootStack.Screen
              name="EquipmentDetail"
              component={EquipmentDetailScreen}
              options={{ title: 'Equipment' }}
            />
            <RootStack.Screen
              name="AdminDashboard"
              component={AdminDashboardScreen}
              options={{ title: 'Admin' }}
            />
          </>
        ) : (
          <RootStack.Screen
            name="Login"
            component={AuthNavigator}
            options={{ headerShown: false }}
          />
        )}
      </RootStack.Navigator>
    </NavigationContainer>
  );
}
