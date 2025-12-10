package com.kumar;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.bytes.ByteArrayDecoder;
import io.netty.handler.codec.bytes.ByteArrayEncoder;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.TrustManagerFactory;
import java.io.InputStream;
import java.security.KeyStore;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateFactory;

public class NettyMtlsClient {
    // Server connection details
//    private static final String SERVER_HOST = "192.168.0.108";
    private static final String SERVER_HOST = "192.168.18.12";

    private static final int SERVER_PORT = 8085;

    // Client certificate and private key (PKCS12 keystore)
    private static final String CLIENT_KEYSTORE_PATH = "certs/client.p12";
    private static final String CLIENT_KEYSTORE_PASSWORD = "qwertyuiop";

    // CA certificate used to verify the server certificate
    private static final String CA_CERT = "certs/server-ca.crt";

    public static void main(String[] args) throws Exception {
        NioEventLoopGroup group = new NioEventLoopGroup();
        try {
            // Load client keystore
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            try (InputStream ksStream = NettyMtlsClient.class.getClassLoader().getResourceAsStream("certs/client.p12")) {
                if (ksStream == null) throw new RuntimeException("Client keystore not found in classpath!");
                keyStore.load(ksStream, CLIENT_KEYSTORE_PASSWORD.toCharArray());
            }
            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(keyStore, CLIENT_KEYSTORE_PASSWORD.toCharArray());


            // --- Load CA certificate ---
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
            trustStore.load(null);
            try (InputStream caStream = NettyMtlsClient.class.getClassLoader().getResourceAsStream(CA_CERT)) {
                if (caStream == null) throw new RuntimeException("CA certificate not found!");
                trustStore.setCertificateEntry("serverCa", cf.generateCertificate(caStream));
            }

            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(trustStore);

            // Build SSL context
            SslContext sslContext = SslContextBuilder.forClient()
                    .keyManager(kmf)
                    .trustManager(tmf)
                    .build();

            // Step 5: Configure Bootstrap and pipeline
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(group)
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) throws Exception {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(sslContext.newHandler(ch.alloc(), SERVER_HOST, SERVER_PORT));
                            pipeline.addLast(new ByteArrayDecoder());
                            pipeline.addLast(new ByteArrayEncoder());
                            pipeline.addLast(new SimpleChannelInboundHandler<byte[]>() {
                                @Override
                                protected void channelRead0(ChannelHandlerContext ctx, byte[] msg) {
//                                    System.out.println("Server replied: " + new String(msg, StandardCharsets.UTF_8));
                                    String received = new String(msg, StandardCharsets.UTF_8);
                                    System.out.println("Client received: " + received);

                                    // Reply back to server (demo)
                                    if (received.contains("Server says")) {
                                        ctx.writeAndFlush("Client echoes back!".getBytes(StandardCharsets.UTF_8));
                                    }                                }

                                @Override
                                public void channelActive(ChannelHandlerContext ctx) {
                                    String message = "Hello mTLS Server!";
                                    ctx.writeAndFlush(message.getBytes(StandardCharsets.UTF_8));
                                }
                            });
                        }

                    });
            ChannelFuture future = bootstrap.connect(SERVER_HOST, SERVER_PORT).sync();
            future.channel().closeFuture().sync();
        } finally {
            group.shutdownGracefully();
        }
    }
}

