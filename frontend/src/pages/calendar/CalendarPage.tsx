import { useState, useMemo } from 'react';
import {
  Box,
  Paper,
  Typography,
  IconButton,
  Chip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  List,
  ListItem,
  ListItemText,
  ListItemIcon,
} from '@mui/material';
import {
  ChevronLeft as ChevronLeftIcon,
  ChevronRight as ChevronRightIcon,
  Event as EventIcon,
  MeetingRoom as MeetingIcon,
} from '@mui/icons-material';
import { useQuery } from '@tanstack/react-query';
import { format, startOfMonth, endOfMonth, eachDayOfInterval, getDay, isSameDay, addMonths, subMonths } from 'date-fns';
import { meetingsApi, activitiesApi } from '../../api/endpoints';
import type { Meeting, Activity } from '../../types';
import PageHeader from '../../components/common/PageHeader';
import SkeletonLoader from '../../components/common/SkeletonLoader';

interface CalendarEvent {
  id: number;
  title: string;
  date: Date;
  type: 'meeting' | 'activity';
  data: Meeting | Activity;
}

const WEEKDAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];

export default function CalendarPage() {
  const [currentDate, setCurrentDate] = useState(new Date());
  const [selectedDate, setSelectedDate] = useState<Date | null>(null);
  const [events, setEvents] = useState<CalendarEvent[]>([]);
  const [dialogOpen, setDialogOpen] = useState(false);

  const { data: meetingsData, isLoading: meetingsLoading } = useQuery({
    queryKey: ['meetings-calendar'],
    queryFn: () => meetingsApi.getAll({ size: 100 }),
  });

  const { data: activitiesData, isLoading: activitiesLoading } = useQuery({
    queryKey: ['activities-calendar'],
    queryFn: () => activitiesApi.getAll({ size: 100 }),
  });

  const calendarEvents = useMemo(() => {
    const allEvents: CalendarEvent[] = [];

    if (meetingsData?.content) {
      meetingsData.content.forEach((meeting) => {
        if (meeting.dateReunion) {
          allEvents.push({
            id: meeting.id,
            title: `Meeting - ${meeting.lieu || 'No location'}`,
            date: new Date(meeting.dateReunion),
            type: 'meeting',
            data: meeting,
          });
        }
      });
    }

    if (activitiesData?.content) {
      activitiesData.content.forEach((activity) => {
        if (activity.createdAt) {
          allEvents.push({
            id: activity.id,
            title: `Activity - ${activity.type}`,
            date: new Date(activity.createdAt),
            type: 'activity',
            data: activity,
          });
        }
      });
    }

    return allEvents;
  }, [meetingsData, activitiesData]);

  const daysInMonth = useMemo(() => {
    const start = startOfMonth(currentDate);
    const end = endOfMonth(currentDate);
    return eachDayOfInterval({ start, end });
  }, [currentDate]);

  const startDayOfWeek = getDay(startOfMonth(currentDate));

  const handlePrevMonth = () => setCurrentDate(subMonths(currentDate, 1));
  const handleNextMonth = () => setCurrentDate(addMonths(currentDate, 1));

  const handleDayClick = (day: Date) => {
    setSelectedDate(day);
    setEvents(
      calendarEvents.filter((event) => isSameDay(event.date, day))
    );
    setDialogOpen(true);
  };

  const getEventsForDay = (day: Date) => {
    return calendarEvents.filter((event) => isSameDay(event.date, day));
  };

  const isLoading = meetingsLoading || activitiesLoading;

  return (
    <Box>
      <PageHeader
        title="Calendar"
        subtitle="View meetings and activities"
      />

      {isLoading ? (
        <SkeletonLoader variant="table" count={5} />
      ) : (
        <Paper sx={{ p: 2 }}>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
            <IconButton onClick={handlePrevMonth}>
              <ChevronLeftIcon />
            </IconButton>
            <Typography variant="h6">
              {format(currentDate, 'MMMM yyyy')}
            </Typography>
            <IconButton onClick={handleNextMonth}>
              <ChevronRightIcon />
            </IconButton>
          </Box>

          <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(7, 1fr)', gap: 0.5 }}>
            {WEEKDAYS.map((day) => (
              <Box
                key={day}
                sx={{
                  p: 1,
                  textAlign: 'center',
                  fontWeight: 'bold',
                  bgcolor: 'grey.100',
                  borderRadius: 1,
                }}
              >
                {day}
              </Box>
            ))}

            {Array.from({ length: startDayOfWeek }).map((_, i) => (
              <Box key={`empty-${i}`} sx={{ p: 1 }} />
            ))}

            {daysInMonth.map((day) => {
              const dayEvents = getEventsForDay(day);
              const isToday = isSameDay(day, new Date());

              return (
                <Box
                  key={day.toISOString()}
                  onClick={() => handleDayClick(day)}
                  sx={{
                    p: 1,
                    minHeight: 80,
                    border: '1px solid',
                    borderColor: isToday ? 'primary.main' : 'grey.300',
                    borderRadius: 1,
                    cursor: 'pointer',
                    bgcolor: isToday ? 'primary.light' : 'background.paper',
                    '&:hover': {
                      bgcolor: 'grey.100',
                    },
                  }}
                >
                  <Typography
                    variant="body2"
                    sx={{
                      fontWeight: isToday ? 'bold' : 'normal',
                      color: isToday ? 'primary.main' : 'text.primary',
                    }}
                  >
                    {format(day, 'd')}
                  </Typography>
                  {dayEvents.slice(0, 2).map((event) => (
                    <Chip
                      key={event.id}
                      label={event.type === 'meeting' ? 'Meeting' : 'Activity'}
                      size="small"
                      color={event.type === 'meeting' ? 'primary' : 'secondary'}
                      sx={{ mt: 0.5, fontSize: '0.7rem', height: 20 }}
                    />
                  ))}
                  {dayEvents.length > 2 && (
                    <Typography variant="caption" display="block" sx={{ mt: 0.5 }}>
                      +{dayEvents.length - 2} more
                    </Typography>
                  )}
                </Box>
              );
            })}
          </Box>
        </Paper>
      )}

      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          {selectedDate && format(selectedDate, 'MMMM d, yyyy')}
        </DialogTitle>
        <DialogContent>
          {events.length === 0 ? (
            <Typography color="text.secondary" sx={{ py: 2 }}>
              No events on this day
            </Typography>
          ) : (
            <List>
              {events.map((event) => (
                <ListItem key={event.id}>
                  <ListItemIcon>
                    {event.type === 'meeting' ? (
                      <MeetingIcon color="primary" />
                    ) : (
                      <EventIcon color="secondary" />
                    )}
                  </ListItemIcon>
                  <ListItemText
                    primary={event.title}
                    secondary={
                      event.type === 'meeting'
                        ? `Location: ${(event.data as Meeting).lieu || 'N/A'}`
                        : `Type: ${(event.data as Activity).type}`
                    }
                  />
                </ListItem>
              ))}
            </List>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Close</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}