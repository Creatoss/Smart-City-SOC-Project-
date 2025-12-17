import grpc
import emergency_pb2
import emergency_pb2_grpc
import time
from datetime import datetime

def test_send_emergency():
    """Test sending an emergency"""
    channel = grpc.insecure_channel('localhost:50051')
    stub = emergency_pb2_grpc.EmergencyServiceStub(channel)
    
    # Create emergency request
    request = emergency_pb2.EmergencyRequest(
        type="accident",
        latitude=34.0522,
        longitude=-118.2437,
        description="Car collision on Main Street with injuries",
        severity=3,
        reporter_id="citizen_12345"
    )
    
    print("Sending emergency alert...")
    response = stub.SendAlert(request)
    
    print(f"\n✅ RESPONSE RECEIVED:")
    print(f"   Emergency ID: {response.emergency_id}")
    print(f"   Status: {response.status}")
    print(f"   Message: {response.message}")
    print(f"   Time: {datetime.fromtimestamp(response.timestamp)}")
    
    return response.emergency_id

def test_check_area():
    """Test checking area for emergencies"""
    channel = grpc.insecure_channel('localhost:50051')
    stub = emergency_pb2_grpc.EmergencyServiceStub(channel)
    
    request = emergency_pb2.AreaCheck(
        latitude=34.0522,
        longitude=-118.2437,
        radius_km=5.0
    )
    
    print("\nChecking area for emergencies...")
    response = stub.CheckArea(request)
    
    print(f"\n📍 AREA STATUS:")
    print(f"   Has Emergency: {'YES' if response.has_emergency else 'NO'}")
    print(f"   Emergency Count: {response.count}")
    
    if response.emergencies:
        print(f"   Active Emergencies:")
        for emergency in response.emergencies:
            print(f"     - {emergency.type}: {emergency.description}")

def test_stream_emergencies():
    """Test streaming emergencies"""
    channel = grpc.insecure_channel('localhost:50051')
    stub = emergency_pb2_grpc.EmergencyServiceStub(channel)
    
    request = emergency_pb2.StreamRequest(
        types=["accident", "fire"],
        min_severity=2
    )
    
    print("\n📡 Starting emergency stream...")
    print("Waiting for emergencies (Ctrl+C to stop)...")
    
    try:
        for emergency in stub.StreamEmergencies(request):
            print(f"\n🚨 STREAM UPDATE:")
            print(f"   Type: {emergency.type.upper()}")
            print(f"   Location: {emergency.latitude}, {emergency.longitude}")
            print(f"   Description: {emergency.description}")
            print(f"   Severity: {'⚠' * emergency.severity}")
            print(f"   Status: {emergency.status}")
            print(f"   Time: {datetime.fromtimestamp(emergency.timestamp)}")
    except KeyboardInterrupt:
        print("\nStream stopped by user")

def interactive_client():
    """Interactive client for testing"""
    channel = grpc.insecure_channel('localhost:50051')
    stub = emergency_pb2_grpc.EmergencyServiceStub(channel)
    
    while True:
        print("\n" + "="*50)
        print("EMERGENCY SERVICE TEST CLIENT")
        print("="*50)
        print("1. Send Emergency Alert")
        print("2. Check Area")
        print("3. Stream Emergencies")
        print("4. Exit")
        
        choice = input("\nSelect option (1-4): ").strip()
        
        if choice == "1":
            print("\nEnter emergency details:")
            emergency_type = input("Type (accident/fire/medical/crime/natural): ").strip().lower()
            lat = float(input("Latitude (e.g., 34.0522): "))
            lon = float(input("Longitude (e.g., -118.2437): "))
            desc = input("Description: ").strip()
            severity = int(input("Severity (1-5): "))
            
            request = emergency_pb2.EmergencyRequest(
                type=emergency_type,
                latitude=lat,
                longitude=lon,
                description=desc,
                severity=severity,
                reporter_id="test_user"
            )
            
            response = stub.SendAlert(request)
            print(f"\n✅ Emergency sent! ID: {response.emergency_id}")
            
        elif choice == "2":
            lat = float(input("Check latitude: "))
            lon = float(input("Check longitude: "))
            radius = float(input("Radius (km): "))
            
            request = emergency_pb2.AreaCheck(
                latitude=lat,
                longitude=lon,
                radius_km=radius
            )
            
            response = stub.CheckArea(request)
            print(f"\n📍 Area Status: {response.count} emergencies found")
            
        elif choice == "3":
            print("\nStarting emergency stream...")
            test_stream_emergencies()
            
        elif choice == "4":
            print("Goodbye!")
            break
            
        else:
            print("Invalid choice!")

if __name__ == '__main__':
    print("🚨 Emergency gRPC Test Client")
    
    # Uncomment for quick tests
    # test_send_emergency()
    # test_check_area()
    # test_stream_emergencies()
    
    # Or use interactive mode
    interactive_client()
