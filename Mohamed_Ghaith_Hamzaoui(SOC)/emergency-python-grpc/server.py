import grpc
from concurrent import futures
import time
import threading
from datetime import datetime
import uuid
import requests
from typing import List, Dict

import emergency_pb2
import emergency_pb2_grpc

# Configuration
REST_API_URL = "http://localhost:5000/api/emergencies"  # Your REST service
GRPC_PORT = 8084


class EmergencyService(emergency_pb2_grpc.EmergencyServiceServicer):
    def __init__(self):
        self.emergencies: Dict[str, emergency_pb2.Emergency] = {}
        self.subscribers: List[grpc.ServerStreamStream] = []
        self.lock = threading.Lock()

    def SendAlert(self, request, context):
        """Handle emergency alert - calls REST API to save it"""
        try:
            # Generate unique ID
            emergency_id = str(uuid.uuid4())[:8]

            # Create emergency object
            emergency = emergency_pb2.Emergency(
                id=emergency_id,
                type=request.type,
                latitude=request.latitude,
                longitude=request.longitude,
                description=request.description,
                severity=request.severity,
                status="active",
                reporter_id=request.reporter_id,
                timestamp=int(time.time()),
            )

            # Store locally
            with self.lock:
                self.emergencies[emergency_id] = emergency

            print("\n🚨 NEW EMERGENCY RECEIVED")
            print(f"   ID: {emergency_id}")
            print(f"   Type: {request.type.upper()}")
            print(f"   Location: {request.latitude}, {request.longitude}")
            print(f"   Severity: {request.severity}/5")
            print(f"   Description: {request.description}")

            # 1. Call REST API to save emergency
            self._save_to_rest_api(emergency)

            # 2. Notify streaming subscribers (not implemented)
            self._notify_subscribers(emergency)

            # Response
            response = emergency_pb2.EmergencyResponse(
                emergency_id=emergency_id,
                status="received",
                message="Emergency logged. Help dispatched to location.",
                timestamp=int(time.time()),
            )
            return response

        except Exception as e:
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details(f"Error processing emergency: {str(e)}")
            return emergency_pb2.EmergencyResponse()

    def StreamEmergencies(self, request, context):
        """Stream emergencies to clients in real-time"""
        client_id = str(uuid.uuid4())[:6]
        print(f"📡 Client {client_id} subscribed to emergencies")

        # Send existing emergencies that match filter
        for emergency in self.emergencies.values():
            if self._matches_filter(emergency, request):
                yield emergency

        # Keep connection alive (simple demo)
        try:
            while True:
                time.sleep(1)
        except Exception:
            print(f"📡 Client {client_id} disconnected")

    def CheckArea(self, request, context):
        """Check if area has emergencies"""
        emergencies_in_area = []

        for emergency in self.emergencies.values():
            distance = self._calculate_distance(
                request.latitude,
                request.longitude,
                emergency.latitude,
                emergency.longitude,
            )
            if distance <= request.radius_km:
                emergencies_in_area.append(emergency)

        response = emergency_pb2.AreaStatus(
            has_emergency=len(emergencies_in_area) > 0,
            count=len(emergencies_in_area),
            emergencies=emergencies_in_area,
        )

        print(f"📍 Area check at ({request.latitude}, {request.longitude})")
        print(f"   Emergencies found: {len(emergencies_in_area)}")

        return response

    def _save_to_rest_api(self, emergency):
        """Call REST API to save and display emergency"""
        try:
            emergency_data = {
                "id": emergency.id,
                "type": emergency.type,
                "latitude": emergency.latitude,
                "longitude": emergency.longitude,
                "description": emergency.description,
                "severity": emergency.severity,
                "status": emergency.status,
                "reporter_id": emergency.reporter_id,
                "timestamp": datetime.fromtimestamp(
                    emergency.timestamp
                ).isoformat(),
            }

            print(f"📤 Sending to REST API at {REST_API_URL}")

            response = requests.post(
                REST_API_URL,
                json=emergency_data,
                headers={"Content-Type": "application/json"},
                timeout=5,
            )

            if response.status_code == 200:
                print("✅ Emergency saved via REST API")
                print(f"   Response: {response.json()}")
            else:
                print(
                    f"⚠️  REST API returned {response.status_code}: {response.text}"
                )

        except requests.exceptions.ConnectionError:
            print(f"❌ Cannot connect to REST API at {REST_API_URL}")
            print("   Make sure your REST service is running!")
        except Exception as e:
            print(f"❌ Error calling REST API: {str(e)}")

    def _notify_subscribers(self, emergency):
        """Notify all streaming clients about new emergency (not implemented)"""
        pass

    def _matches_filter(self, emergency, filter_request):
        """Check if emergency matches streaming filter"""
        if filter_request.types and emergency.type not in filter_request.types:
            return False
        if (
            filter_request.min_severity
            and emergency.severity < filter_request.min_severity
        ):
            return False
        return True

    def _calculate_distance(self, lat1, lon1, lat2, lon2):
        """Simplified distance calculation"""
        return abs(lat1 - lat2) + abs(lon1 - lon2)

    def get_stats(self):
        """Get server statistics"""
        with self.lock:
            return {
                "total_emergencies": len(self.emergencies),
                "active_emergencies": sum(
                    1
                    for e in self.emergencies.values()
                    if e.status == "active"
                ),
                "types": list(set(e.type for e in self.emergencies.values())),
            }


def run_server():
    """Start the gRPC server with TLS (for gateway)"""
    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    emergency_pb2_grpc.add_EmergencyServiceServicer_to_server(
        EmergencyService(), server
    )

    # Load TLS key and cert
    with open("server.key", "rb") as f:
        private_key = f.read()
    with open("server.crt", "rb") as f:
        certificate_chain = f.read()

    server_creds = grpc.ssl_server_credentials(
        ((private_key, certificate_chain),)
    )
    server.add_secure_port(f"[::]:{GRPC_PORT}", server_creds)

    server.start()

    print("\n" + "=" * 50)
    print("🚨 EMERGENCY gRPC SERVER STARTED (TLS)")
    print("=" * 50)
    print(f"Port: {GRPC_PORT}")
    print(f"REST API: {REST_API_URL}")
    print("Status: Waiting for emergencies...")
    print("=" * 50 + "\n")
    print("Available emergency types:")
    print("  - accident, fire, medical, crime, natural")
    print("Severity: 1 (low) to 5 (critical)")

    try:
        while True:
            time.sleep(3600)
    except KeyboardInterrupt:
        print("\n👋 Shutting down server...")
        server.stop(0)


if __name__ == "__main__":
    run_server()
