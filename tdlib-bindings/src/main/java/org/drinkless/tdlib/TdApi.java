package org.drinkless.tdlib;

/**
 * TDLib generated Java API bindings (stub).
 *
 * This file is a STUB placeholder. The real bindings are generated from the
 * pinned TDLib revision (tools/tdlib/TDLIB_VERSION) using the official
 * Android build scripts (tools/tdlib/build-*.sh) and the same revision's
 * td_api.tl scheme. Do not hand-edit this file in production — regenerate it
 * from the TDLib source.
 *
 * TDLib revision: 1.8.71 (commit f10611ee1f03f91ddae8185483a1ccfd3d664668)
 * Native library: libtdjni.so (loaded by Client)
 * Package: org.drinkless.tdlib
 *
 * Only the classes/methods referenced by CloudVault are included here.
 */
@SuppressWarnings({"unused", "deprecation"})
public class TdApi {

  /** Base type for all TDLib objects. */
  public static class Object {
  }

  /** Base type for all TDLib functions (requests). */
  public static class Function<T extends Object> extends Object {
  }

  /** Returned on error of any function call. */
  public static class Error extends Object {
    public int code;
    public String message;

    public Error() {
    }

    public Error(int code, String message) {
      this.code = code;
      this.message = message;
    }
  }

  /** Returned on success of certain function calls. */
  public static class Ok extends Object {
  }

  // ========================================================================
  // Authorization states
  // ========================================================================

  public static class AuthorizationState extends Object {
  }

  public static class AuthorizationStateWaitTdlibParameters extends AuthorizationState {
  }

  public static class AuthorizationStateWaitPhoneNumber extends AuthorizationState {
    public String phoneNumber;
    public boolean allowFlashCalls;
    public boolean isCurrentPhoneNumber;
    public boolean allowAppLinks;
  }

  public static class AuthorizationStateWaitCode extends AuthorizationState {
    public String phoneNumber;
    public AuthenticationCodeType codeType;
    public int timeout;
  }

  public static class AuthorizationStateWaitOtherDeviceConfirmation extends AuthorizationState {
    public String link;
  }

  public static class AuthorizationStateWaitRegistration extends AuthorizationState {
    public String termsOfService;
  }

  public static class AuthorizationStateWaitPassword extends AuthorizationState {
    public String passwordHint;
    public boolean hasPassword;
    public boolean hasRecoveryEmailAddress;
  }

  public static class AuthorizationStateWaitEmailAddress extends AuthorizationState {
  }

  public static class AuthorizationStateWaitEmailCode extends AuthorizationState {
    public String emailAddress;
  }

  public static class AuthorizationStateReady extends AuthorizationState {
  }

  public static class AuthorizationStateLoggingOut extends AuthorizationState {
  }

  public static class AuthorizationStateClosing extends AuthorizationState {
  }

  public static class AuthorizationStateClosed extends AuthorizationState {
  }

  // ========================================================================
  // Authorization code types
  // ========================================================================

  public static class AuthenticationCodeType extends Object {
  }

  public static class AuthenticationCodeTypeSms extends AuthenticationCodeType {
    public int length;
  }

  public static class AuthenticationCodeTypeCall extends AuthenticationCodeType {
    public int length;
  }

  public static class AuthenticationCodeTypeFlashCall extends AuthenticationCodeType {
    public String pattern;
  }

  public static class AuthenticationCodeTypeMissedCall extends AuthenticationCodeType {
    public String phoneNumberPrefix;
    public int length;
  }

  // ========================================================================
  // Updates
  // ========================================================================

  public static class Update extends Object {
  }

  public static class UpdateAuthorizationState extends Update {
    public AuthorizationState authorizationState;
  }

  public static class UpdateConnectionState extends Update {
    public boolean hasPendingNetworkRequests;
    public boolean onlyLocal;
  }

  public static class UpdateOption extends Update {
    public String name;
    public OptionValue value;
  }

  public static class OptionValue extends Object {
  }

  public static class OptionValueInteger extends OptionValue {
    public int value;
  }

  public static class OptionValueString extends OptionValue {
    public String value;
  }

  public static class UpdateNewChat extends Update {
    public Chat chat;
  }

  public static class UpdateSupergroup extends Update {
    public Supergroup supergroup;
  }

  public static class UpdateSupergroupFullInfo extends Update {
    public SupergroupFullInfo supergroupFullInfo;
  }

  public static class UpdateChatTitle extends Update {
    public long chatId;
    public String title;
  }

  public static class UpdateChatPhoto extends Update {
    public long chatId;
    public ChatPhoto photo;
  }

  public static class UpdateChatPermissions extends Update {
    public long chatId;
    public ChatPermissions permissions;
  }

  public static class UpdateChatMember extends Update {
    public long chatId;
    public int memberId;
    public ChatMemberStatus status;
  }

  public static class UpdateChatHasProtectedContent extends Update {
    public long chatId;
    public boolean hasProtectedContent;
  }

  public static class UpdateNewMessage extends Update {
    public Message message;
  }

  public static class UpdateMessageContent extends Update {
    public long chatId;
    public int messageId;
    public MessageContent content;
  }

  public static class UpdateMessageEdited extends Update {
    public Message message;
  }

  public static class UpdateDeleteMessages extends Update {
    public long chatId;
    public int[] messageIds;
    public boolean isPermanent;
  }

  public static class UpdateMessageSendSucceeded extends Update {
    public int oldMessageId;
    public long chatId;
    public int newMessageId;
  }

  public static class UpdateMessageSendFailed extends Update {
    public int oldMessageId;
    public long chatId;
    public int sendState;
    public Error error;
  }

  public static class UpdateFile extends Update {
    public File file;
  }

  public static class UpdateFileGenerationStart extends Update {
    public long generationId;
  }

  public static class UpdateFileGenerationStop extends Update {
    public long generationId;
  }

  public static class User extends Object {
    public long id;
    public boolean isBot;
    public String firstName;
    public String lastName;
    public String username;
    public String phoneNumber;
    public String languageCode;
  }

  // ========================================================================
  // Chats
  // ========================================================================

  public static class Chat extends Object {
    public long id;
    public int type;
    public String title;
    public String username;
    public String description;
    public Photo photo;
    public int permissions;
    public boolean hasProtectedContent;
    public boolean isMarkedAsUnread;
    public int order;
    public boolean isPinned;
    public boolean canBeRepliedOnly;
    public boolean hasScheduledMessages;
    public int lastMessage;
    public int unreadCount;
  }

  public static class ChatPhoto extends Object {
    public long smallFileId;
    public long bigFileId;
  }

  public static class ChatPermissions extends Object {
    public boolean canSendMessages;
    public boolean canSendMediaMessages;
  }

  public static class ChatMemberStatus extends Object {
  }

  public static class ChatMemberStatusMember extends ChatMemberStatus {
  }

  public static class ChatMemberStatusAdministrator extends ChatMemberStatus {
  }

  public static class ChatMemberStatusRestricted extends ChatMemberStatus {
  }

  public static class ChatMemberStatusLeft extends ChatMemberStatus {
  }

  public static class ChatMemberStatusBanned extends ChatMemberStatus {
  }

  public static class Supergroup extends Object {
    public long id;
    public String title;
    public String username;
    public String description;
    public boolean isVerified;
    public boolean isRestricted;
    public boolean isScam;
    public boolean isFake;
    public boolean hasProtectedContent;
    public boolean isForum;
    public Photo photo;
  }

  public static class SupergroupFullInfo extends Object {
    public long supergroupId;
    public String description;
    public int memberCount;
    public int availableReactions;
  }

  public static class Photo extends Object {
    public PhotoSize[] sizes;
  }

  public static class PhotoSize extends Object {
    public String type;
    public PhotoSizeType sizeType;
    public long fileId;
    public int width;
    public int height;
    public int fileSize;
  }

  public static class PhotoSizeType extends Object {
  }

  public static class PhotoSizeTypeRegular extends PhotoSizeType {
  }

  // ========================================================================
  // Messages and content
  // ========================================================================

  public static class Message extends Object {
    public int id;
    public long senderId;
    public int sendingState;
    public int sendState;
    public int date;
    public int editDate;
    public MessageContent content;
    public long[] replyToMessageIds;
    public MessageForwardInfo forwardInfo;
  }

  public static class MessageContent extends Object {
  }

  public static class MessagePhoto extends MessageContent {
    public Photo photo;
    public String caption;
  }

  public static class MessageVideo extends MessageContent {
    public Video video;
    public String caption;
  }

  public static class MessageDocument extends MessageContent {
    public Document document;
    public String caption;
  }

  public static class MessageAudio extends MessageContent {
    public Audio audio;
    public String caption;
  }

  public static class MessageAnimation extends MessageContent {
    public Animation animation;
    public String caption;
  }

  public static class MessageText extends MessageContent {
    public String text;
  }

  public static class Video extends Object {
    public long duration;
    public int width;
    public int height;
    public String fileName;
    public String mimeType;
    public int fileSize;
    public Photo thumbnail;
  }

  public static class Document extends Object {
    public String fileName;
    public String mimeType;
    public int fileSize;
    public Photo thumbnail;
  }

  public static class Audio extends Object {
    public long duration;
    public String title;
    public String performer;
    public String fileName;
    public String mimeType;
    public int fileSize;
  }

  public static class Animation extends Object {
    public long duration;
    public String fileName;
    public String mimeType;
    public int fileSize;
    public Photo thumbnail;
  }

  public static class File extends Object {
    public long id;
    public int size;
    public boolean downloading;
    public boolean uploading;
    public int downloadPriority;
    public int downloadOffset;
    public int downloadedPrefixSize;
    public int downloadedSize;
    public int uploadPriority;
    public int uploadedSize;
    public boolean isDownloadActive;
    public boolean isUploadActive;
    public LocalFile local;
    public RemoteFile remote;
  }

  public static class LocalFile extends Object {
    public String path;
    public long size;
    public boolean canBeDownloaded;
    public boolean canBeUploaded;
    public boolean isDownloadingActive;
    public boolean isUploadingActive;
    public int downloadOffset;
    public long downloadedSize;
    public int downloadFailure;
    public int downloadFailureError;
    public boolean isUploadingActive;
    public long uploadedSize;
    public int uploadFailure;
    public int uploadFailureError;
  }

  public static class RemoteFile extends Object {
    public String id;
    public String uniqueId;
    public int size;
  }

  public static class MessageForwardInfo extends Object {
    public long date;
    public long senderId;
    public String senderName;
  }

  // ========================================================================
  // Inputs
  // ========================================================================

  public static class InputFile extends Object {
  }

  public static class InputFileLocal extends InputFile {
    public String path;
  }

  public static class InputFileRemote extends InputFile {
    public String id;
  }

  public static class InputMessageContent extends Object {
  }

  public static class InputMessageText extends InputMessageContent {
    public String text;
  }

  public static class InputMessageDocument extends InputMessageContent {
    public InputFile document;
    public String caption;
  }

  public static class InputMessagePhoto extends InputMessageContent {
    public InputFile photo;
    public String caption;
  }

  public static class InputMessageVideo extends InputMessageContent {
    public InputFile video;
    public String caption;
  }

  // ========================================================================
  // Requests (Authorization)
  // ========================================================================

  public static class SetTdlibParameters extends Function<Ok> {
    public boolean useTestDc;
    public String databaseDirectory;
    public String filesDirectory;
    public byte[] databaseEncryptionKey;
    public boolean useFileDatabase;
    public boolean useChatInfoDatabase;
    public boolean useMessageDatabase;
    public boolean useSecretChats;
    public int apiId;
    public String apiHash;
    public String systemLanguageCode;
    public String deviceModel;
    public String systemVersion;
    public String applicationVersion;
  }

  public static class SetAuthenticationPhoneNumber extends Function<Ok> {
    public String phoneNumber;
    public boolean allowFlashCalls;
    public boolean isCurrentPhoneNumber;
    public boolean allowAppLinks;
  }

  public static class CheckAuthenticationCode extends Function<Ok> {
    public String code;
  }

  public static class CheckAuthenticationPassword extends Function<Ok> {
    public String password;
  }

  public static class RegisterUser extends Function<Ok> {
    public String firstName;
    public String lastName;
  }

  public static class SetLoginEmailAddress extends Function<Ok> {
    public String emailAddress;
  }

  public static class CheckLoginEmailAddressCode extends Function<Ok> {
    public String code;
  }

  public static class LogOut extends Function<Ok> {
  }

  public static class Close extends Function<Ok> {
  }

  public static class GetAuthorizationState extends Function<AuthorizationState> {
  }

  public static class GetMe extends Function<User> {
  }

  // ========================================================================
  // Requests (Chats / sources)
  // ========================================================================

  public static class CreateNewSupergroupChat extends Function<Chat> {
    public String title;
    public boolean isChannel;
    public boolean isForum;
    public boolean forImport;
    public String description;
    public String location;
    public int messageAutoDeleteTime;
  }

  public static class SearchPublicChat extends Function<Chat> {
    public String username;
  }

  public static class CheckChatInviteLink extends Function<Chat> {
    public String inviteLink;
  }

  public static class GetChat extends Function<Chat> {
    public long chatId;
  }

  public static class JoinChat extends Function<Ok> {
    public long chatId;
  }

  public static class JoinChatByInviteLink extends Function<Chat> {
    public String inviteLink;
  }

  public static class GetSupergroup extends Function<Supergroup> {
    public long supergroupId;
  }

  public static class GetSupergroupFullInfo extends Function<SupergroupFullInfo> {
    public long supergroupId;
  }

  public static class GetChatHistory extends Function<Message[]> {
    public long chatId;
    public int fromMessageId;
    public int offset;
    public int limit;
    public int onlyLocal;
  }

  public static class GetFile extends Function<File> {
    public long fileId;
    public int offset;
    public int limit;
    public boolean synchronous;
  }

  public static class DownloadFile extends Function<Ok> {
    public long fileId;
    public int priority;
    public int offset;
    public int limit;
    public boolean synchronous;
  }

  public static class CancelDownloadFile extends Function<Ok> {
    public long fileId;
  }

  public static class SendMessage extends Function<Message> {
    public long chatId;
    public int replyToMessageId;
    public int[] options;
    public InputMessageContent inputMessageContent;
  }

  public static class GetRemoteFile extends Function<RemoteFile> {
    public long fileId;
  }

  public static class SetLogVerbosityLevel extends Function<Ok> {
    public int newVerbosityLevel;
  }

  public static class GetOption extends Function<Object> {
    public String name;
  }
}
