package com.example.project.soap;

import jakarta.xml.soap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SoapClientTest {

    private SoapClient soapClient;

    @BeforeEach
    void setUp() {
        soapClient = new SoapClient();
    }

    @Test
    void callSoap_returnsValidSoapResponse_whenConnectionSucceeds() throws Exception {
        SOAPMessage mockResponse = mock(SOAPMessage.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), eq("http://192.168.0.100:90/iclock/WebAPIService.asmx")))
                .thenReturn(mockResponse);
        doNothing().when(mockResponse).writeTo(any());

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            SOAPMessage result = soapClient.callSoap("2024-01-01", "2024-01-31");

            assertNotNull(result);
            assertSame(mockResponse, result);
        }
    }

    @Test
    void callSoap_callsConnectionWithCorrectUrl() throws Exception {
        SOAPMessage mockResponse = mock(SOAPMessage.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenReturn(mockResponse);
        doNothing().when(mockResponse).writeTo(any());

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            soapClient.callSoap("2024-01-01", "2024-01-31");

            ArgumentCaptor<Object> urlCaptor = ArgumentCaptor.forClass(Object.class);
            verify(mockConnection).call(any(SOAPMessage.class), urlCaptor.capture());
            assertEquals("http://192.168.0.100:90/iclock/WebAPIService.asmx", urlCaptor.getValue());
        }
    }

    @Test
    void callSoap_throwsException_whenConnectionFails() throws Exception {
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any()))
                .thenThrow(new SOAPException("Connection refused"));

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            Exception exception = assertThrows(Exception.class,
                    () -> soapClient.callSoap("2024-01-01", "2024-01-31"));

            assertNotNull(exception);
            assertTrue(exception instanceof SOAPException || exception.getCause() instanceof SOAPException
                    || exception.getMessage() != null);
        }
    }

    @Test
    void callSoap_throwsException_whenFactoryCreationFails() throws Exception {
        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance)
                    .thenThrow(new SOAPException("Factory not available"));

            assertThrows(Exception.class, () -> soapClient.callSoap("2024-01-01", "2024-01-31"));
        }
    }

    @Test
    void callSoap_buildsRequestWithCorrectDateTimeFormat() throws Exception {
        SOAPMessage mockResponse = mock(SOAPMessage.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);

        ArgumentCaptor<SOAPMessage> requestCaptor = ArgumentCaptor.forClass(SOAPMessage.class);

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(requestCaptor.capture(), any())).thenReturn(mockResponse);
        doNothing().when(mockResponse).writeTo(any());

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            soapClient.callSoap("2024-01-01", "2024-01-31");

            SOAPMessage capturedRequest = requestCaptor.getValue();
            assertNotNull(capturedRequest);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            capturedRequest.writeTo(baos);
            String requestXml = baos.toString();