import { useState } from 'react';
import './App.css';

interface Message {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  actions?: Action[];
}

interface Action {
  type: string;
  label: string;
  payload: string;
}

function App() {
  const [messages, setMessages] = useState<Message[]>([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);

  const sendMessage = async (text: string) => {
    if (!text.trim() || loading) return;

    const userMessage: Message = {
      id: Date.now().toString(),
      role: 'user',
      content: text,
    };

    setMessages((prev) => [...prev, userMessage]);
    setInput('');
    setLoading(true);

    try {
      const response = await fetch('/api/chat', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ message: text }),
      });

      const data = await response.json();

      const assistantMessage: Message = {
        id: (Date.now() + 1).toString(),
        role: 'assistant',
        content: data.message || '응답을 받지 못했습니다.',
        actions: data.actions,
      };

      setMessages((prev) => [...prev, assistantMessage]);
    } catch (error) {
      console.error('Error:', error);
      const errorMessage: Message = {
        id: (Date.now() + 1).toString(),
        role: 'assistant',
        content: '오류가 발생했습니다. 다시 시도해주세요.',
      };
      setMessages((prev) => [...prev, errorMessage]);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    sendMessage(input);
  };

  const handleActionClick = (action: Action) => {
    if (action.type === 'question') {
      try {
        const payload = JSON.parse(action.payload);
        sendMessage(payload.message);
      } catch (error) {
        console.error('Invalid action payload:', error);
      }
    } else if (action.type === 'redirect') {
      try {
        const payload = JSON.parse(action.payload);
        console.log('Redirect to:', payload.url);
        alert(`상품 페이지로 이동: ${payload.url}`);
      } catch (error) {
        console.error('Invalid action payload:', error);
      }
    }
  };

  return (
    <div className="chat-container">
      <header className="chat-header">
        <button className="back-button" onClick={() => window.history.back()}>
          ←
        </button>
        <div className="header-content">
          <div className="logo">🐾 BOLD_PAWS</div>
          <div className="subtitle">AI 챗봇이 바로 답변드려요</div>
        </div>
        <button className="menu-button">⋮</button>
      </header>

      <div className="messages-container">
        {messages.length === 0 && (
          <div className="empty-state">
            <p>무엇을 도와드릴까요?</p>
            <p className="empty-subtitle">리뷰 관련 질문을 해보세요</p>
          </div>
        )}

        {messages.map((message) => (
          <div key={message.id} className={`message ${message.role}`}>
            {message.role === 'assistant' && (
              <div className="avatar">🐶</div>
            )}
            <div className="message-content">
              <p>{message.content}</p>
              {message.actions && message.actions.length > 0 && (
                <div className="action-buttons">
                  {message.actions.map((action, index) => (
                    <button
                      key={index}
                      className="action-button"
                      onClick={() => handleActionClick(action)}
                    >
                      {action.label}
                    </button>
                  ))}
                </div>
              )}
            </div>
            {message.role === 'user' && (
              <div className="avatar user-avatar">👤</div>
            )}
          </div>
        ))}

        {loading && (
          <div className="message assistant">
            <div className="avatar">🐶</div>
            <div className="message-content loading">
              <div className="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        )}
      </div>

      <form className="input-container" onSubmit={handleSubmit}>
        <input
          type="text"
          className="message-input"
          placeholder="AI 챗봇에게 질문해주세요..."
          value={input}
          onChange={(e) => setInput(e.target.value)}
          disabled={loading}
        />
        <button
          type="submit"
          className="send-button"
          disabled={!input.trim() || loading}
        >
          ➤
        </button>
      </form>
    </div>
  );
}

export default App;
