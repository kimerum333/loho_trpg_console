import type { Message } from '../appTypes';

export function MessageBar({ message }: { message: Exclude<Message, null> }) {
  return <div className={`message-bar ${message.tone}`}>{message.text}</div>;
}
