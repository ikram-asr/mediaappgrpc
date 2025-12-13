package ma.xproce.mediaserver.service;

import io.grpc.stub.StreamObserver;
import ma.xproce.mediaappgrpc.proto.UploadVideoRequest;
import ma.xproce.mediaappgrpc.proto.VideoIdRequest;
import ma.xproce.mediaappgrpc.proto.VideoServiceGrpc;
import ma.xproce.mediaserver.dao.entities.Creator;
import ma.xproce.mediaserver.dao.entities.Video;
import ma.xproce.mediaserver.dao.repositories.CreatorRepository;
import ma.xproce.mediaserver.dao.repositories.VideoRepository;
import ma.xproce.mediaserver.mappers.CreatorMapper;
import ma.xproce.mediaserver.mappers.VideoMapper;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@GrpcService
@Service
public class VideoService extends VideoServiceGrpc.VideoServiceImplBase {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private CreatorRepository creatorRepository;

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private CreatorMapper creatorMapper;

    @Override
    @Transactional
    public void uploadVideo(UploadVideoRequest request, StreamObserver<ma.xproce.mediaappgrpc.proto.Video> responseObserver) {
        try {
            // Créer le créateur directement (pas de recherche pour éviter les problèmes de transaction)
            Creator creatorEntity = new Creator();
            creatorEntity.setName(request.getCreator().getName());
            creatorEntity.setEmail(request.getCreator().getEmail());
            creatorEntity = creatorRepository.save(creatorEntity);

            // Créer la vidéo
            Video videoEntity = new Video();
            videoEntity.setName(request.getTitle());
            videoEntity.setDescription(request.getDescription());
            videoEntity.setUrl(request.getUrl());
            videoEntity.setCreator(creatorEntity);
            videoEntity = videoRepository.save(videoEntity);

            // Debug logging: print created IDs
            System.out.println("[VideoService] Created Creator id=" + creatorEntity.getId() + ", Video id=" + videoEntity.getId());

            // Convertir l'entité en proto Video
            ma.xproce.mediaappgrpc.proto.Video videoProto = videoMapper.fromVideoEntityToVideoProto(videoEntity);

            // Envoyer la réponse
            responseObserver.onNext(videoProto);
            responseObserver.onCompleted();
        } catch (Exception ex) {
            // Log exception and return a proper gRPC status so client doesn't receive UNKNOWN
            ex.printStackTrace();
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Server error while uploading video: " + ex.getMessage())
                            .withCause(ex)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void getVideo(VideoIdRequest request, StreamObserver<ma.xproce.mediaappgrpc.proto.Video> responseObserver) {
        try {
            Integer videoId = Integer.parseInt(request.getId());
            Optional<Video> videoEntity = videoRepository.findById(videoId);
            
            if (videoEntity.isPresent()) {
                ma.xproce.mediaappgrpc.proto.Video videoProto = videoMapper.fromVideoEntityToVideoProto(videoEntity.get());
                responseObserver.onNext(videoProto);
                responseObserver.onCompleted();
            } else {
                responseObserver.onError(
                    io.grpc.Status.NOT_FOUND
                        .withDescription("Video with id " + request.getId() + " not found")
                        .asRuntimeException()
                );
            }
        } catch (NumberFormatException e) {
            responseObserver.onError(
                io.grpc.Status.INVALID_ARGUMENT
                    .withDescription("Invalid video id format: " + request.getId())
                    .asRuntimeException()
            );
        } catch (Exception ex) {
            responseObserver.onError(ex);
        }
    }
}
