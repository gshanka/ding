# Architecture

## Data flow

`MainActivity` creates an `InboxRepository` with the available connectors. The repository calls each `MessageConnector`, combines the results, and sorts them by timestamp. `InboxViewModel` exposes the result as UI state, and `InboxScreen` renders the inbox.

## Connector contract

A messaging integration implements `MessageConnector` and returns a list of the shared `Message` model. Connector IDs must be stable so messages can be identified across reloads.

The MVP includes only `SmsMessageConnector`. Other services should be added only when an allowed integration method is available.

## SMS connector

`SmsMessageConnector` reads `Telephony.Sms.CONTENT_URI` on the IO dispatcher. It requires `READ_SMS` permission and converts provider rows into shared messages. `SmsAccess` also provides the default-SMS-app role request used by the UI.

## Adding a messaging service

1. Implement `MessageConnector` using the service's allowed API or bridge.
2. Map service messages to the shared `Message` model.
3. Add the connector to the repository in `MainActivity`.
4. Add unit tests with fake connectors and document authentication, privacy, and rate-limit behavior.
