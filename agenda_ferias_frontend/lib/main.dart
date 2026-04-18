// lib/main.dart
import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:provider/provider.dart';
import 'theme/app_theme.dart';
import 'services/api_client.dart';
import 'widgets/layout/main_layout.dart';
import 'widgets/layout/side_menu.dart';
import 'providers/advertencias_provider.dart';
import 'providers/restauracion_provider.dart'; // 👈 NUEVO

void main() {
  ApiClient.init('http://localhost:8080');
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (_) => MenuState()),
        ChangeNotifierProvider(create: (_) => AdvertenciasProvider()),
        ChangeNotifierProvider(create: (_) => RestauracionProvider()), // 👈 NUEVO
      ],
      child: MaterialApp(
        title: 'Agenda Ferias',
        theme: AppTheme.darkTheme,
        debugShowCheckedModeBanner: false,
        locale: const Locale('es'),
        localizationsDelegates: const [
          GlobalMaterialLocalizations.delegate,
          GlobalWidgetsLocalizations.delegate,
          GlobalCupertinoLocalizations.delegate,
        ],
        supportedLocales: const [Locale('es')],
        home: const MainLayout(),
      ),
    );
  }
}