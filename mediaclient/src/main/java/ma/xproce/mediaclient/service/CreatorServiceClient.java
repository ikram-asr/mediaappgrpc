package ma.xproce.mediaclient.service;

import ma.xproce.mediaappgrpc.proto.Creator;
import ma.xproce.mediaappgrpc.proto.CreatorIdRequest;
import ma.xproce.mediaappgrpc.proto.CreatorServiceGrpc;
import ma.xproce.mediaappgrpc.proto.Video;
import ma.xproce.mediaappgrpc.proto.VideoStream;
import ma.xproce.mediaclient.dto.CreatorDto;
import ma.xproce.mediaclient.dto.VideoDto;
import ma.xproce.mediaclient.dto.VideoStreamDto;
import ma.xproce.mediaclient.mapper.CreatorMapper;
import ma.xproce.mediaclient.mapper.VideoMapper;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CreatorServiceClient {

    @GrpcClient("mediaserver")
    private CreatorServiceGrpc.CreatorServiceBlockingStub stub;

    @Autowired
    private CreatorMapper creatorMapper;

    @Autowired
    private VideoMapper videoMapper;

    public CreatorDto getCreator(String creatorId) {
        CreatorIdRequest request = CreatorIdRequest.newBuilder()
                .setId(creatorId)
                .build();
        Creator creator = stub.getCreator(request);
        CreatorDto creatorDto = creatorMapper.fromCreatorProtoToCreatorDto(creator);
        return creatorDto;
    }

    public List<VideoDto> getCreatorVideosList(String creatorId) {
        CreatorIdRequest request = CreatorIdRequest.newBuilder()
                .setId(creatorId)
                .build();
        VideoStream videoStream = stub.getCreatorVideos(request);
        List<VideoDto> videoDtos = videoStream.getVideosList().stream()
                .map(videoMapper::fromVideoProtoToVideoDto)
                .collect(Collectors.toList());
        return videoDtos;
    }

    public VideoStreamDto getCreatorVideos(String creatorId) {
        CreatorIdRequest request = CreatorIdRequest.newBuilder()
                .setId(creatorId)
                .build();
        VideoStream videoStream = stub.getCreatorVideos(request);
        List<VideoDto> videoDtos = videoStream.getVideosList().stream()
                .map(videoMapper::fromVideoProtoToVideoDto)
                .collect(Collectors.toList());
        System.out.println("[CreatorServiceClient] fetched " + videoDtos.size() + " videos for creatorId=" + creatorId);
        return new VideoStreamDto(videoDtos);
    }
}

