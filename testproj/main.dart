import 'package:graphql_client_generator/generated/client/GQClient.dart';

import 'dart:async';
import 'package:web_socket_channel/web_socket_channel.dart';

void main(List<String> args) async {
  var client = GQClient(
      (text) => Future.value(text), WsAdapter("ws://localhost:8080/graphql"));
  client.subscriptions.watchCar().listen((response) {
    print("car = ${response.data.toJson()}");
  });

  await Future.delayed(Duration(seconds: 3));
  print("second sub now!");
  client.subscriptions.watchCar().listen((response) {
    print("car2 = ${response.data.toJson()}");
  });

   await Future.delayed(Duration(seconds: 3));
  print("gender sub now!");
  client.subscriptions.watchGender().map((e) => e.data)
  .listen((gender) {
    print("Gender = ${gender.toJson()}");
  });
}

class WsAdapter implements WebSocketAdapter {
  final String url;
  WebSocketChannel? _channel;
  var _controller = StreamController<String>.broadcast();

  WsAdapter(this.url);

  @override
  Future<void> onConnectionReady() async {
    _channel = WebSocketChannel.connect(Uri.parse(url));

    _channel!.stream.listen(
      (event) {
        if (!_controller.isClosed) _controller.add(event);
      },
      onDone: () {
        _controller.close();
        _controller = StreamController<String>.broadcast();
      },
      onError: (error) {
        _controller.addError(error);
      },
    );
  }

  @override
  Stream<String> get onMessageStream => _controller.stream.asBroadcastStream();

  @override
  void sendMessage(String message) {
    if (_channel != null) {
      _channel!.sink.add(message);
    } else {
      throw StateError('WebSocket connection is not ready');
    }
  }

  @override
  void close() {
    print("close called !");
    _channel?.sink.close();
    _channel = null;
    _controller = StreamController<String>.broadcast();
  }
}
