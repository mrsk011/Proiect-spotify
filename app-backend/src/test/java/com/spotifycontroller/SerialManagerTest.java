package com.spotifycontroller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.requests.data.player.SkipUsersPlaybackToNextTrackRequest;
import se.michaelthelin.spotify.requests.data.player.SkipUsersPlaybackToPreviousTrackRequest;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SerialManagerTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private SpotifyApi spotifyApi;

    private SerialManager serialManager;

    @BeforeEach
    void setUp() {
        serialManager = new SerialManager(spotifyApi);
    }

    @Test
    @DisplayName("NEXT command executes skip to next track")
    void testHandleHardwareCommand_Next() throws Exception {
        SkipUsersPlaybackToNextTrackRequest.Builder mockBuilder = mock(SkipUsersPlaybackToNextTrackRequest.Builder.class);
        SkipUsersPlaybackToNextTrackRequest mockRequest = mock(SkipUsersPlaybackToNextTrackRequest.class);

        when(spotifyApi.skipUsersPlaybackToNextTrack()).thenReturn(mockBuilder);
        when(mockBuilder.build()).thenReturn(mockRequest);

        serialManager.handleHardwareCommand("NEXT");

        verify(mockRequest, times(1)).execute();
        verify(spotifyApi, never()).skipUsersPlaybackToPreviousTrack();
    }

    @Test
    @DisplayName("PREVIOUS command executes skip to previous track")
    void testHandleHardwareCommand_Previous() throws Exception {
        SkipUsersPlaybackToPreviousTrackRequest.Builder mockBuilder = mock(SkipUsersPlaybackToPreviousTrackRequest.Builder.class);
        SkipUsersPlaybackToPreviousTrackRequest mockRequest = mock(SkipUsersPlaybackToPreviousTrackRequest.class);

        when(spotifyApi.skipUsersPlaybackToPreviousTrack()).thenReturn(mockBuilder);
        when(mockBuilder.build()).thenReturn(mockRequest);

        serialManager.handleHardwareCommand("PREVIOUS");

        verify(mockRequest, times(1)).execute();
        verify(spotifyApi, never()).skipUsersPlaybackToNextTrack();
    }

    @Test
    @DisplayName("Unknown command triggers no API calls")
    void testHandleHardwareCommand_Unknown() {
        serialManager.handleHardwareCommand("RANDOM_DATA");

        verifyNoInteractions(spotifyApi);
    }
}