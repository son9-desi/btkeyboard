import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

const ch = MethodChannel('hid');

void main() => runApp(MaterialApp(theme: ThemeData.dark(), home: const Home()));

class Home extends StatefulWidget {
  const Home({super.key});
  @override
  State<Home> createState() => _HomeState();
}

class _HomeState extends State<Home> {
  String status = 'กด "เริ่ม" แล้วจับคู่จากคอม';
  bool shift = false, ctrl = false;

  // ชื่อปุ่ม : รหัส HID
  static final rows = <Map<String, int>>[
    {'Esc': 41, 'Tab': 43, 'Del': 76, '⌫': 42},
    {for (var i = 0; i < 10; i++) '1234567890'[i]: 30 + i},
    for (final r in ['qwertyuiop', 'asdfghjkl', 'zxcvbnm'])
      {for (final c in r.split('')) c: c.codeUnitAt(0) - 93},
    {'-': 45, '=': 46, '[': 47, ']': 48, ';': 51, "'": 52, ',': 54, '.': 55, '/': 56},
    {'←': 80, '↓': 81, '↑': 82, '→': 79},
  ];

  @override
  void initState() {
    super.initState();
    ch.setMethodCallHandler((c) async {
      if (c.method == 'status') setState(() => status = c.arguments);
    });
  }

  void send(int code, [int? mod]) {
    ch.invokeMethod('key', {
      'mod': mod ?? (ctrl ? 1 : 0) | (shift ? 2 : 0),
      'code': code,
    });
    setState(() => shift = ctrl = false);
  }

  Future<void> pick() async {
    final list = await ch.invokeListMethod<String>('devices') ?? [];
    if (!mounted) return;
    final d = await showDialog<String>(
      context: context,
      builder: (c) => SimpleDialog(
        title: const Text('เลือกคอมที่จับคู่แล้ว'),
        children: [
          for (final d in list)
            SimpleDialogOption(
              onPressed: () => Navigator.pop(c, d),
              child: Text(d),
            ),
        ],
      ),
    );
    if (d != null) ch.invokeMethod('connect', d.split('\n').last);
  }

  Widget key(String label, VoidCallback onTap, {int flex = 1, bool on = false}) =>
      Expanded(
        flex: flex,
        child: Padding(
          padding: const EdgeInsets.all(2),
          child: FilledButton(
            style: FilledButton.styleFrom(
              padding: EdgeInsets.zero,
              minimumSize: const Size(0, 46),
              backgroundColor: on ? Colors.teal : Colors.grey.shade800,
              foregroundColor: Colors.white,
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(6)),
            ),
            onPressed: onTap,
            child: Text(label),
          ),
        ),
      );

  @override
  Widget build(BuildContext context) => Scaffold(
        body: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(4),
            child: Column(children: [
              Text(status),
              Row(children: [
                key('เริ่ม', () => ch.invokeMethod('start')),
                key('เชื่อมต่อ', pick),
              ]),
              for (final r in rows)
                Row(children: [
                  for (final e in r.entries) key(e.key, () => send(e.value)),
                ]),
              Row(children: [
                key('Shift', () => setState(() => shift = !shift), on: shift),
                key('Ctrl', () => setState(() => ctrl = !ctrl), on: ctrl),
                key('ไทย/EN', () => send(44, 8)), // Win + Space
                key('Space', () => send(44), flex: 2),
                key('Enter', () => send(40)),
              ]),
            ]),
          ),
        ),
      );
}
