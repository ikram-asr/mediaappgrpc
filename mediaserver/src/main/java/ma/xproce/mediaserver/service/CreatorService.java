package ma.xproce.mediaserver.service;

import io.grpc.stub.StreamObserver;
import org.springframework.transaction.annotation.Transactional;
import ma.xproce.mediaappgrpc.proto.CreatorIdRequest;
import ma.xproce.mediaappgrpc.proto.CreatorServiceGrpc;
import ma.xproce.mediaappgrpc.proto.VideoStream;
import ma.xproce.mediaserver.dao.entities.Creator;
import ma.xproce.mediaserver.dao.entities.Video;
import ma.xproce.mediaserver.dao.repositories.CreatorRepository;
import ma.xproce.mediaserver.mappers.CreatorMapper;
import ma.xproce.mediaserver.mappers.VideoMapper;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@GrpcService
@Service
public class CreatorService extends CreatorServiceGrpc.CreatorServiceImplBase {

    @Autowired
    private CreatorRepository creatorRepository;

    @Autowired
    private ma.xproce.mediaserver.dao.repositories.VideoRepository videoRepository;

    @Autowired
    private CreatorMapper creatorMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Override
    public void getCreator(CreatorIdRequest request, StreamObserver<ma.xproce.mediaappgrpc.proto.Creator> responseObserver) {
        try {
            Integer creatorId = Integer.parseInt(request.getId());
            Optional<Creator> creatorEntity = creatorRepository.findById(creatorId);
            
            if (creatorEntity.isPresent()) {
                ma.xproce.mediaappgrpc.proto.Creator creatorProto = creatorMapper.fromCreatorEntityToCreatorProto(creatorEntity.get());
                responseObserver.onNext(creatorProto);
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                    io.grpc.Status.NOT_FOUND
                        .withDescription("Creator with id " + request.getId() + " not found")
                        .asRuntimeException()
                );
            }
        } catch (NumberFormatException e) {
            responseObserver.onError(
                io.grpc.Status.INVALID_ARGUMENT
                    .withDescription("Invalid creator id format: " + request.getId())
                    .asRuntimeException()
            );
        } catch (Exception ex) {
            responseObserver.onError(ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void getCreatorVideos(CreatorIdRequest request, StreamObserver<VideoStream> responseObserver) {
        try {
            Integer creatorId = Integer.parseInt(request.getId());

            // Verify creator exists
            boolean exists = creatorRepository.existsById(creatorId);
            if (!exists) {
                responseObserver.onError(
                    io.grpc.Status.NOT_FOUND
                        .withDescription("Creator with id " + request.getId() + " not found")
                        .asRuntimeException()
                );
                return;
            }

            // Fetch videos directly by creator id to avoid stale/bi-directional collection issues
            List<Video> videos = videoRepository.findByCreator_Id(creatorId);

            // Debug logging: show what we fetched
            System.out.println("[CreatorService] Fetching videos for creatorId=" + creatorId + ", found=" + (videos != null ? videos.size() : 0));
            if (videos != null) {
                for (Video v : videos) {
                    System.out.println("[CreatorService] video id=" + v.getId() + ", creator_id=" + (v.getCreator() != null ? v.getCreator().getId() : "<null>"));
                }
            }

            // Convertir les entités Video en proto Video
            List<ma.xproce.mediaappgrpc.proto.Video> videoProtos = videos.stream()
                    .map(videoMapper::fromVideoEntityToVideoProto)
                    .collect(Collectors.toList());

            // Construire le VideoStream
            VideoStream videoStream = VideoStream.newBuilder()
                    .addAllVideos(videoProtos)
                    .build();

            responseObserver.onNext(videoStream);
            responseObserver.onCompleted();
        } catch (NumberFormatException e) {
            responseObserver.onError(
                io.grpc.Status.INVALID_ARGUMENT
                    .withDescription("Invalid creator id format: " + request.getId())
                    .asRuntimeException()
            );
        } catch (Exception ex) {
            responseObserver.onError(ex);
        }
    }
}

