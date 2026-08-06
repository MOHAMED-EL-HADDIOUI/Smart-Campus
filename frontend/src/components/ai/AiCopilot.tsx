import React, { useState, useRef, useEffect } from 'react';
import {
  Box,
  Paper,
  TextField,
  IconButton,
  Typography,
  List,
  ListItem,
  ListItemAvatar,
  Avatar,
  CircularProgress,
  Chip,
  Tooltip,
} from '@mui/material';
import {
  Send as SendIcon,
  ThumbUp as ThumbUpIcon,
  ThumbDown as ThumbDownIcon,
  ContentCopy as CopyIcon,
  Source as SourceIcon,
} from '@mui/icons-material';

interface Message {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  citations?: Citation[];
  timestamp: string;
}

interface Citation {
  id: string;
  content: string;
  score: number;
  documentName: string;
}

interface AiCopilotProps {
  copilotType: 'student' | 'professor' | 'registrar' | 'administrator';
  organizationId: number;
  onSendMessage: (message: string, conversationId?: string) => Promise<{
    content: string;
    citations: Citation[];
  }>;
  onFeedback: (messageId: string, rating: number) => Promise<void>;
}

const AiCopilot: React.FC<AiCopilotProps> = ({
  copilotType,
  organizationId: _organizationId,
  onSendMessage,
  onFeedback,
}) => {
  const [messages, setMessages] = useState<Message[]>([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [conversationId, _setConversationId] = useState<string | undefined>();
  const messagesEndRef = useRef<HTMLDivElement>(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const getCopilotName = () => {
    switch (copilotType) {
      case 'student': return 'Student Copilot';
      case 'professor': return 'Professor Copilot';
      case 'registrar': return 'Registrar Copilot';
      case 'administrator': return 'Administrator Copilot';
      default: return 'AI Copilot';
    }
  };

  const getSuggestedPrompts = () => {
    switch (copilotType) {
      case 'student':
        return [
          'What courses are required for my major?',
          'When is the exam period?',
          'How do I register for classes?',
        ];
      case 'professor':
        return [
          'Help me create a rubric for this assignment',
          'What are the department policies on grading?',
          'Generate a lesson plan for next week',
        ];
      case 'registrar':
        return [
          'What are the graduation requirements?',
          'How do students request a transcript?',
          'What is the policy on course withdrawals?',
        ];
      case 'administrator':
        return [
          'Show me the enrollment trends',
          'What are the current KPIs?',
          'Summarize the recent audit logs',
        ];
      default:
        return [];
    }
  };

  const handleSend = async () => {
    if (!input.trim() || loading) return;

    const userMessage: Message = {
      id: Date.now().toString(),
      role: 'user',
      content: input,
      timestamp: new Date().toISOString(),
    };

    setMessages(prev => [...prev, userMessage]);
    setInput('');
    setLoading(true);

    try {
      const response = await onSendMessage(input, conversationId);

      const assistantMessage: Message = {
        id: (Date.now() + 1).toString(),
        role: 'assistant',
        content: response.content,
        citations: response.citations,
        timestamp: new Date().toISOString(),
      };

      setMessages(prev => [...prev, assistantMessage]);
    } catch (error) {
      console.error('Failed to get response:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleFeedback = async (messageId: string, rating: number) => {
    try {
      await onFeedback(messageId, rating);
    } catch (error) {
      console.error('Failed to submit feedback:', error);
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', height: '100%' }}>
      {/* Header */}
      <Paper sx={{ p: 2, mb: 2 }}>
        <Typography variant="h6">{getCopilotName()}</Typography>
        <Typography variant="body2" color="text.secondary">
          Ask questions about your {copilotType === 'student' ? 'studies' : copilotType === 'professor' ? 'teaching' : 'work'}
        </Typography>
      </Paper>

      {/* Messages */}
      <Box sx={{ flex: 1, overflow: 'auto', mb: 2 }}>
        {messages.length === 0 && (
          <Box sx={{ p: 3, textAlign: 'center' }}>
            <Typography variant="body1" color="text.secondary" gutterBottom>
              Suggested prompts:
            </Typography>
            {getSuggestedPrompts().map((prompt, index) => (
              <Chip
                key={index}
                label={prompt}
                onClick={() => setInput(prompt)}
                sx={{ m: 0.5 }}
              />
            ))}
          </Box>
        )}

        <List>
          {messages.map((message) => (
            <ListItem key={message.id} alignItems="flex-start">
              <ListItemAvatar>
                <Avatar sx={{ bgcolor: message.role === 'user' ? 'primary.main' : 'secondary.main' }}>
                  {message.role === 'user' ? 'U' : 'AI'}
                </Avatar>
              </ListItemAvatar>
              <Box sx={{ flex: 1 }}>
                <Paper sx={{ p: 2, bgcolor: message.role === 'user' ? 'grey.100' : 'background.paper' }}>
                  <Typography variant="body1" sx={{ whiteSpace: 'pre-wrap' }}>
                    {message.content}
                  </Typography>
                </Paper>

                {/* Citations */}
                {message.citations && message.citations.length > 0 && (
                  <Box sx={{ mt: 1 }}>
                    <Chip
                      icon={<SourceIcon />}
                      label={`${message.citations.length} sources`}
                      size="small"
                      sx={{ mr: 1 }}
                    />
                    {message.citations.slice(0, 2).map((citation) => (
                      <Tooltip key={citation.id} title={citation.content}>
                        <Chip
                          label={citation.documentName}
                          size="small"
                          variant="outlined"
                          sx={{ mr: 0.5 }}
                        />
                      </Tooltip>
                    ))}
                  </Box>
                )}

                {/* Actions */}
                {message.role === 'assistant' && (
                  <Box sx={{ mt: 1, display: 'flex', gap: 1 }}>
                    <IconButton size="small" onClick={() => handleFeedback(message.id, 5)}>
                      <ThumbUpIcon fontSize="small" />
                    </IconButton>
                    <IconButton size="small" onClick={() => handleFeedback(message.id, 1)}>
                      <ThumbDownIcon fontSize="small" />
                    </IconButton>
                    <IconButton size="small" onClick={() => navigator.clipboard.writeText(message.content)}>
                      <CopyIcon fontSize="small" />
                    </IconButton>
                  </Box>
                )}
              </Box>
            </ListItem>
          ))}
        </List>

        {loading && (
          <Box sx={{ display: 'flex', justifyContent: 'center', p: 2 }}>
            <CircularProgress size={24} />
          </Box>
        )}

        <div ref={messagesEndRef} />
      </Box>

      {/* Input */}
      <Paper sx={{ p: 2 }}>
        <Box sx={{ display: 'flex', gap: 1 }}>
          <TextField
            fullWidth
            multiline
            maxRows={4}
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyPress={handleKeyPress}
            placeholder="Ask a question..."
            disabled={loading}
          />
          <IconButton
            color="primary"
            onClick={handleSend}
            disabled={!input.trim() || loading}
          >
            <SendIcon />
          </IconButton>
        </Box>
      </Paper>
    </Box>
  );
};

export default AiCopilot;
