package org.gqlclient.generated.interfaces;

import org.gqlclient.generated.client.GQClient.GQException;

public interface GQSubscriptionListener<T> {

  void onMessage(T response);

  default void onError(GQException error){}

  default void onComplete() {}
}

