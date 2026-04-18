// lib/services/api_client.dart
// Cliente HTTP para comunicarse con el backend. Incluye logs y manejo de errores.
import 'dart:convert';
import 'package:http/http.dart' as http;

class ApiClient {
  static late String baseUrl;

  static void init(String url) {
    baseUrl = url;
  }

  static Future<dynamic> get(String path) async {
    final url = Uri.parse('$baseUrl$path');
    print('📡 GET $url');
    final response = await http.get(url);
    return _handleResponse(response, url.toString());
  }

  static Future<dynamic> post(String path, Map<String, dynamic> body) async {
    final url = Uri.parse('$baseUrl$path');
    print('📡 POST $url');
    print('📦 Body: $body');
    final response = await http.post(
      url,
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(body),
    );
    return _handleResponse(response, url.toString(), body);
  }

  static Future<dynamic> put(String path, Map<String, dynamic> body) async {
    final url = Uri.parse('$baseUrl$path');
    print('📡 PUT $url');
    print('📦 Body: $body');
    final response = await http.put(
      url,
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(body),
    );
    return _handleResponse(response, url.toString(), body);
  }

  static Future<dynamic> delete(String path) async {
    final url = Uri.parse('$baseUrl$path');
    print('📡 DELETE $url');
    final response = await http.delete(url, headers: {'Content-Type': 'application/json'});
    return _handleResponse(response, url.toString());
  }

  static dynamic _handleResponse(http.Response response, String url, [dynamic requestBody]) {
    if (response.statusCode >= 200 && response.statusCode < 300) {
      return jsonDecode(response.body);
    } else {
      print('❌ ERROR en $url');
      print('   Código: ${response.statusCode}');
      print('   Respuesta: ${response.body}');
      if (requestBody != null) {
        print('   Request body: $requestBody');
      }
      try {
        final error = jsonDecode(response.body);
        if (error is Map && error.containsKey('error')) {
          final errorDetail = error['error'];
          final message = errorDetail['message'] ?? 'Error en la petición';
          final code = errorDetail['code'] ?? 'UNKNOWN';
          throw Exception('$code: $message');
        } else {
          throw Exception('Error ${response.statusCode}: ${response.reasonPhrase}');
        }
      } catch (_) {
        throw Exception('Error ${response.statusCode}: ${response.reasonPhrase}');
      }
    }
  }
}