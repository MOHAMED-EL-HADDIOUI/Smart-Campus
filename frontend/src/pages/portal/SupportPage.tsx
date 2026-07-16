import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Button,
  TextField,
  Grid,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
  ListItemSecondaryAction,
  Chip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Accordion,
  AccordionSummary,
  AccordionDetails,
  Alert,
} from '@mui/material';
import {
  ExpandMore as ExpandMoreIcon,
  HelpOutline as HelpIcon,
  Email as EmailIcon,
  Chat as ChatIcon,
  Description as DocIcon,
  BugReport as BugIcon,
} from '@mui/icons-material';

interface Ticket {
  id: string;
  subject: string;
  status: 'open' | 'in_progress' | 'resolved' | 'closed';
  priority: 'low' | 'medium' | 'high';
  createdAt: string;
  updatedAt: string;
}

interface SupportPageProps {
  tickets: Ticket[];
  onCreateTicket: (subject: string, description: string, priority: string) => Promise<void>;
  faq: Array<{ question: string; answer: string }>;
}

const SupportPage: React.FC<SupportPageProps> = ({
  tickets,
  onCreateTicket,
  faq,
}) => {
  const [createDialogOpen, setCreateDialogOpen] = useState(false);
  const [ticketSubject, setTicketSubject] = useState('');
  const [ticketDescription, setTicketDescription] = useState('');
  const [ticketPriority, setTicketPriority] = useState('medium');
  const [loading, setLoading] = useState(false);

  const handleCreateTicket = async () => {
    if (!ticketSubject || !ticketDescription) return;
    
    setLoading(true);
    try {
      await onCreateTicket(ticketSubject, ticketDescription, ticketPriority);
      setCreateDialogOpen(false);
      setTicketSubject('');
      setTicketDescription('');
      setTicketPriority('medium');
    } catch (error) {
      console.error('Failed to create ticket:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'open': return 'warning';
      case 'in_progress': return 'info';
      case 'resolved': return 'success';
      case 'closed': return 'default';
      default: return 'default';
    }
  };

  const getPriorityColor = (priority: string) => {
    switch (priority) {
      case 'high': return 'error';
      case 'medium': return 'warning';
      case 'low': return 'info';
      default: return 'default';
    }
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h4" gutterBottom>
        Support Center
      </Typography>

      <Grid container spacing={3}>
        {/* Quick Actions */}
        <Grid item xs={12} md={4}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Get Help
              </Typography>
              
              <List>
                <ListItem button onClick={() => setCreateDialogOpen(true)}>
                  <ListItemIcon>
                    <BugIcon />
                  </ListItemIcon>
                  <ListItemText primary="Report an Issue" />
                </ListItem>
                <ListItem button>
                  <ListItemIcon>
                    <EmailIcon />
                  </ListItemIcon>
                  <ListItemText primary="Email Support" />
                </ListItem>
                <ListItem button>
                  <ListItemIcon>
                    <ChatIcon />
                  </ListItemIcon>
                  <ListItemText primary="Live Chat" />
                </ListItem>
                <ListItem button>
                  <ListItemIcon>
                    <DocIcon />
                  </ListItemIcon>
                  <ListItemText primary="Documentation" />
                </ListItem>
              </List>
            </CardContent>
          </Card>
        </Grid>

        {/* My Tickets */}
        <Grid item xs={12} md={8}>
          <Card>
            <CardContent>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                <Typography variant="h6">My Tickets</Typography>
                <Button
                  variant="contained"
                  size="small"
                  onClick={() => setCreateDialogOpen(true)}
                >
                  New Ticket
                </Button>
              </Box>
              
              <List>
                {tickets.map((ticket) => (
                  <ListItem key={ticket.id}>
                    <ListItemText
                      primary={ticket.subject}
                      secondary={`Created: ${new Date(ticket.createdAt).toLocaleDateString()}`}
                    />
                    <ListItemSecondaryAction>
                      <Chip
                        label={ticket.status}
                        color={getStatusColor(ticket.status) as any}
                        size="small"
                        sx={{ mr: 1 }}
                      />
                      <Chip
                        label={ticket.priority}
                        color={getPriorityColor(ticket.priority) as any}
                        size="small"
                      />
                    </ListItemSecondaryAction>
                  </ListItem>
                ))}
                {tickets.length === 0 && (
                  <ListItem>
                    <ListItemText primary="No tickets yet" />
                  </ListItem>
                )}
              </List>
            </CardContent>
          </Card>
        </Grid>

        {/* FAQ */}
        <Grid item xs={12}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Frequently Asked Questions
              </Typography>
              
              {faq.map((item, index) => (
                <Accordion key={index}>
                  <AccordionSummary expandIcon={<ExpandMoreIcon />}>
                    <Typography>{item.question}</Typography>
                  </AccordionSummary>
                  <AccordionDetails>
                    <Typography>{item.answer}</Typography>
                  </AccordionDetails>
                </Accordion>
              ))}
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Create Ticket Dialog */}
      <Dialog open={createDialogOpen} onClose={() => setCreateDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Create Support Ticket</DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            margin="dense"
            label="Subject"
            fullWidth
            value={ticketSubject}
            onChange={(e) => setTicketSubject(e.target.value)}
          />
          <TextField
            margin="dense"
            label="Description"
            fullWidth
            multiline
            rows={4}
            value={ticketDescription}
            onChange={(e) => setTicketDescription(e.target.value)}
          />
          <TextField
            margin="dense"
            label="Priority"
            fullWidth
            select
            value={ticketPriority}
            onChange={(e) => setTicketPriority(e.target.value)}
          >
            <option value="low">Low</option>
            <option value="medium">Medium</option>
            <option value="high">High</option>
          </TextField>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCreateDialogOpen(false)}>Cancel</Button>
          <Button
            onClick={handleCreateTicket}
            disabled={loading || !ticketSubject || !ticketDescription}
          >
            {loading ? 'Creating...' : 'Create Ticket'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default SupportPage;
